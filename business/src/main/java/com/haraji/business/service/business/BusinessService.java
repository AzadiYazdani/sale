
package com.haraji.business.service.business;

import com.haraji.baseinfo.database.repository.business.ActivityTypeRepository;
import com.haraji.baseinfo.database.repository.location.CityRepository;
import com.haraji.business.api.branch.BusinessBranchCreateRequest;
import com.haraji.business.api.business.AdminBusinessCreateRequest;
import com.haraji.business.api.business.BusinessCreateRequest;
import com.haraji.business.api.social.BusinessSocialLinkCreateRequest;
import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.constant.BusinessType;
import com.haraji.business.constant.BusinessVerificationStatus;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.database.entity.member.BusinessMemberEntity;
import com.haraji.business.database.entity.social.BusinessSocialLinkEntity;
import com.haraji.business.database.repository.branch.BusinessBranchRepository;
import com.haraji.business.database.repository.business.BusinessRepository;
import com.haraji.business.database.repository.member.BusinessMemberRepository;
import com.haraji.common.constant.EntityType;
import com.haraji.common.exception.EntityNotFoundException;
import com.haraji.user.database.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final BusinessBranchRepository businessBranchRepository;
    private final ActivityTypeRepository activityTypeRepository;
    private final CityRepository cityRepository;
    private final UserRepository userRepository;
    private final BusinessMemberRepository businessMemberRepository;

    public BusinessEntity register(BusinessCreateRequest request, Long userId) {
        return createBusiness(request, userId, userId);
    }

    public BusinessEntity registerByAdmin(
            AdminBusinessCreateRequest request,
            Long adminUserId) {

        if (request == null || request.business() == null) {
            throw new IllegalArgumentException("Business information is required");
        }

        Long ownerUserId = request.ownerUserId();

        userRepository.findById(ownerUserId)
                .orElseThrow(() ->
                        new EntityNotFoundException(EntityType.USER, ownerUserId)
                );

        return createBusiness(request.business(), adminUserId, ownerUserId);
    }

    public BusinessEntity update(Long businessId, Long userId, BusinessEntity updatedBusiness) {
        BusinessEntity business = getByIdAndOwner(businessId, userId);

        validateBasicInformation(updatedBusiness);

        business.setName(updatedBusiness.getName());
        business.setDescription(updatedBusiness.getDescription());
        business.setBusinessType(updatedBusiness.getBusinessType());
        business.setActivityType(updatedBusiness.getActivityType());

        if (business.getVerificationStatus() == BusinessVerificationStatus.VERIFIED ||
                business.getVerificationStatus() == BusinessVerificationStatus.REJECTED ||
                business.getVerificationStatus() == BusinessVerificationStatus.PENDING_REVIEW) {
            business.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);
        }

        return businessRepository.save(business);
    }

    @Transactional(readOnly = true)
    public BusinessEntity getById(Long businessId) {
        return businessRepository.findById(businessId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS, businessId));
    }

    @Transactional(readOnly = true)
    public BusinessEntity getByIdAndOwner(Long businessId, Long userId) {
        return businessRepository
                .findByIdAndMembers_UserIdAndMembers_RoleAndMembers_Status(
                        businessId,
                        userId,
                        BusinessMemberRole.OWNER,
                        BusinessMemberStatus.ACTIVE
                )
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS, businessId));
    }

    @Transactional(readOnly = true)
    public Page<BusinessEntity> getMyBusinesses(Long userId, Pageable pageable) {
        return businessRepository.findAllByMembers_UserIdAndMembers_RoleAndMembers_Status(
                userId,
                BusinessMemberRole.OWNER,
                BusinessMemberStatus.ACTIVE,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<BusinessEntity> getAll(Pageable pageable) {
        return businessRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<BusinessEntity> getByVerificationStatus(BusinessVerificationStatus verificationStatus, Pageable pageable) {
        return businessRepository.findAllByVerificationStatus(verificationStatus, pageable);
    }

    @Transactional(readOnly = true)
    public Page<BusinessEntity> searchByName(String name, Pageable pageable) {
        if (!StringUtils.hasText(name)) {
            return businessRepository.findAll(pageable);
        }

        return businessRepository.findAllByNameContainingIgnoreCase(name.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<BusinessEntity> getPendingReview(Pageable pageable) {
        return businessRepository.findAllByVerificationStatus(
                BusinessVerificationStatus.PENDING_REVIEW,
                pageable
        );
    }

    @Transactional
    public BusinessEntity verify(Long businessId, Long adminUserId) {
        BusinessEntity business = getById(businessId);

        validatePendingReview(business);

        business.setVerificationStatus(BusinessVerificationStatus.VERIFIED);
        business.setReviewedByUserId(adminUserId);
        business.setReviewedAt(LocalDateTime.now());
        business.setRejectionReason(null);

        return businessRepository.save(business);
    }

    @Transactional
    public BusinessEntity reject(Long businessId, Long adminUserId, String rejectionReason) {
        BusinessEntity business = getById(businessId);

        validatePendingReview(business);

        if (rejectionReason == null || rejectionReason.isBlank()) {
            throw new IllegalArgumentException("علت رد کسب‌وکار الزامی است");
        }

        business.setVerificationStatus(BusinessVerificationStatus.REJECTED);
        business.setReviewedByUserId(adminUserId);
        business.setReviewedAt(LocalDateTime.now());
        business.setRejectionReason(rejectionReason.trim());

        return businessRepository.save(business);
    }

    private void validatePendingReview(BusinessEntity business) {
        if (business.getVerificationStatus() != BusinessVerificationStatus.PENDING_REVIEW) {
            throw new IllegalStateException("این کسب‌وکار در انتظار بررسی نیست");
        }
    }

    public BusinessEntity submitForReview(Long businessId, Long userId) {
        BusinessEntity business = getByIdAndOwner(businessId, userId);

        if (business.getVerificationStatus() == BusinessVerificationStatus.SUSPENDED) {
            throw new IllegalStateException("Suspended business cannot be submitted for review");
        }

        validateBasicInformation(business);
        validateBusinessType(business);

        business.setVerificationStatus(BusinessVerificationStatus.PENDING_REVIEW);
        return businessRepository.save(business);
    }

    private void validateBasicInformation(BusinessEntity business) {
        if (business == null) {
            throw new IllegalArgumentException("Business information is required");
        }

        if (!StringUtils.hasText(business.getName())) {
            throw new IllegalArgumentException("Business name is required");
        }

        if (business.getName().trim().length() > 200) {
            throw new IllegalArgumentException("Business name cannot exceed 200 characters");
        }

        if (business.getBusinessType() == null) {
            throw new IllegalArgumentException("Business type is required");
        }

        if (business.getActivityType() == null || business.getActivityType().getId() == null) {
            throw new IllegalArgumentException("Activity type is required");
        }

        Long activityTypeId = business.getActivityType().getId();

        if (!activityTypeRepository.existsById(activityTypeId)) {
            throw new EntityNotFoundException(EntityType.ACTIVITY_TYPE, activityTypeId);
        }
    }

    private void validateBusinessType(BusinessEntity business) {
        long activeBranchCount = businessBranchRepository.countByBusiness_IdAndActive(business.getId(), true);

        if (business.getBusinessType() == BusinessType.SINGLE && activeBranchCount != 1) {
            throw new IllegalArgumentException("A single-location business must have exactly one active branch");
        }

        if (business.getBusinessType() == BusinessType.MULTI && activeBranchCount == 0) {
            throw new IllegalArgumentException("At least one active branch is required for a multi-branch business");
        }
    }

    private void validateRegistrationType(BusinessCreateRequest request) {
        int branchCount = request.branches() == null ? 0 : request.branches().size();
        int socialLinkCount = request.socialLinks() == null ? 0 : request.socialLinks().size();

        if (request.businessType() == BusinessType.SINGLE && branchCount != 1) {
            throw new IllegalArgumentException(
                    "A single-location business must have exactly one branch"
            );
        }

        if (request.businessType() == BusinessType.MULTI && branchCount < 1) {
            throw new IllegalArgumentException(
                    "A multi-branch business must have at least one branch"
            );
        }

        if (request.businessType() == BusinessType.ONLINE && socialLinkCount < 1) {
            throw new IllegalArgumentException(
                    "An online business must have at least one social link"
            );
        }
    }

    private BusinessEntity createBusiness(
            BusinessCreateRequest request,
            Long createdByUserId,
            Long ownerUserId) {

        if (request == null) {
            throw new IllegalArgumentException("Business information is required");
        }

        BusinessEntity business = new BusinessEntity();

        business.setName(request.name().trim());
        business.setDescription(request.description());
        business.setBusinessType(request.businessType());
        business.setCreatedByUserId(createdByUserId);
        business.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);

        business.setActivityType(
                activityTypeRepository.findById(request.activityTypeId())
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        EntityType.ACTIVITY_TYPE,
                                        request.activityTypeId()
                                ))
        );

        validateRegistrationType(request);

        if (request.branches() != null) {
            for (BusinessBranchCreateRequest branchRequest : request.branches()) {
                BusinessBranchEntity branch = new BusinessBranchEntity();

                branch.setName(branchRequest.name().trim());
                branch.setCity(
                        cityRepository.findById(branchRequest.cityId())
                                .orElseThrow(() ->
                                        new EntityNotFoundException(
                                                EntityType.CITY,
                                                branchRequest.cityId()
                                        ))
                );
                branch.setAddress(branchRequest.address().trim());
                branch.setPostalCode(branchRequest.postalCode());
                branch.setTelephone(branchRequest.telephone());
                branch.setMobile(branchRequest.mobile());
                branch.setManagerName(branchRequest.managerName());
                branch.setLatitude(branchRequest.latitude());
                branch.setLongitude(branchRequest.longitude());
                branch.setActive(true);
                branch.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);

                business.addBranch(branch);
            }
        }

        if (request.socialLinks() != null) {
            for (BusinessSocialLinkCreateRequest linkRequest : request.socialLinks()) {
                BusinessSocialLinkEntity socialLink = new BusinessSocialLinkEntity();

                socialLink.setPlatform(linkRequest.platform());
                socialLink.setUrl(linkRequest.url().trim());
                socialLink.setTitle(linkRequest.title());
                socialLink.setActive(true);

                business.addSocialLink(socialLink);
            }
        }

        BusinessMemberEntity owner = new BusinessMemberEntity();
        owner.setUserId(ownerUserId);
        owner.setRole(BusinessMemberRole.OWNER);
        owner.setStatus(BusinessMemberStatus.ACTIVE);

        business.addMember(owner);

        return businessRepository.save(business);
    }
}


package com.haraji.business.service.branch;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.constant.BusinessType;
import com.haraji.business.constant.BusinessVerificationStatus;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.database.repository.branch.BusinessBranchRepository;
import com.haraji.business.database.repository.business.BusinessRepository;
import com.haraji.common.constant.EntityType;
import com.haraji.common.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BusinessBranchService {

    private final BusinessBranchRepository branchRepository;
    private final BusinessRepository businessRepository;

    public BusinessBranchEntity create(Long businessId, Long userId, BusinessBranchEntity branch) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateBusinessType(business);
        validateBranch(branch);
        validateBranchLimit(business);

        branch.setId(null);
        branch.setBusiness(business);
        branch.setActive(true);
        branch.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);

        business.addBranch(branch);
        invalidateBusinessVerification(business);

        return branchRepository.save(branch);
    }

    public BusinessBranchEntity update(Long businessId, Long branchId, Long userId, BusinessBranchEntity updatedBranch) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);
        BusinessBranchEntity branch = getBranch(businessId, branchId);

        validateBranch(updatedBranch);

        branch.setName(updatedBranch.getName());
        branch.setCity(updatedBranch.getCity());
        branch.setAddress(updatedBranch.getAddress());
        branch.setPostalCode(updatedBranch.getPostalCode());
        branch.setTelephone(updatedBranch.getTelephone());
        branch.setMobile(updatedBranch.getMobile());
        branch.setManagerName(updatedBranch.getManagerName());
        branch.setLatitude(updatedBranch.getLatitude());
        branch.setLongitude(updatedBranch.getLongitude());

        if (branch.getVerificationStatus() == BusinessVerificationStatus.VERIFIED ||
                branch.getVerificationStatus() == BusinessVerificationStatus.REJECTED ||
                branch.getVerificationStatus() == BusinessVerificationStatus.PENDING_REVIEW) {
            branch.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);
        }

        invalidateBusinessVerification(business);

        return branchRepository.save(branch);
    }

    @Transactional(readOnly = true)
    public BusinessBranchEntity getById(Long branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found"));
    }

    @Transactional(readOnly = true)
    public BusinessBranchEntity getByIdAndBusiness(Long businessId, Long branchId) {
        return getBranch(businessId, branchId);
    }

    @Transactional(readOnly = true)
    public List<BusinessBranchEntity> getByBusiness(Long businessId) {
        return branchRepository.findAllByBusiness_IdOrderByIdAsc(businessId);
    }

    @Transactional(readOnly = true)
    public Page<BusinessBranchEntity> getActiveByBusiness(Long businessId, Pageable pageable) {
        return branchRepository.findAllByBusiness_IdAndActive(businessId, true, pageable);
    }

    public BusinessBranchEntity deactivate(Long businessId, Long branchId, Long userId) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);
        BusinessBranchEntity branch = getBranch(businessId, branchId);

        if (!branch.isActive()) {
            return branch;
        }

        long activeBranchCount = branchRepository.countByBusiness_IdAndActive(businessId, true);

        if (isPhysicalBusiness(business) && activeBranchCount <= 1 &&
                business.getVerificationStatus() == BusinessVerificationStatus.VERIFIED) {
            throw new IllegalStateException("A verified physical business must have at least one active branch");
        }

        branch.deactivate();

        if (branch.getVerificationStatus() == BusinessVerificationStatus.VERIFIED ||
                branch.getVerificationStatus() == BusinessVerificationStatus.REJECTED ||
                branch.getVerificationStatus() == BusinessVerificationStatus.PENDING_REVIEW) {
            branch.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);
        }

        invalidateBusinessVerification(business);

        return branchRepository.save(branch);
    }

    public BusinessBranchEntity activate(Long businessId, Long branchId, Long userId) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);
        BusinessBranchEntity branch = getBranch(businessId, branchId);

        if (branch.isActive()) {
            return branch;
        }

        validateBusinessType(business);
        validateBranchLimit(business);

        branch.activate();
        branch.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);

        invalidateBusinessVerification(business);

        return branchRepository.save(branch);
    }

    private BusinessEntity getOwnedBusiness(Long businessId, Long userId) {
        return businessRepository
                .findByIdAndMembers_UserIdAndMembers_RoleAndMembers_Status(
                        businessId,
                        userId,
                        BusinessMemberRole.OWNER,
                        BusinessMemberStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(EntityType.BUSINESS, businessId)
                );
    }

    private BusinessBranchEntity getBranch(Long businessId, Long branchId) {
        return branchRepository.findByIdAndBusiness_Id(branchId, businessId)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found"));
    }

    private void validateBusinessType(BusinessEntity business) {
        if (!isPhysicalBusiness(business)) {
            throw new IllegalStateException("Online businesses cannot have physical branches");
        }
    }

    private boolean isPhysicalBusiness(BusinessEntity business) {
        return business.getBusinessType() == BusinessType.SINGLE ||
                business.getBusinessType() == BusinessType.MULTI;
    }

    private void validateBranchLimit(BusinessEntity business) {
        if (business.getBusinessType() == BusinessType.SINGLE &&
                branchRepository.countByBusiness_IdAndActive(business.getId(), true) >= 1) {
            throw new IllegalStateException("A single-location business cannot have more than one active branch");
        }
    }

    private void validateBranch(BusinessBranchEntity branch) {
        if (branch == null) {
            throw new IllegalArgumentException("Branch information is required");
        }

        if (!StringUtils.hasText(branch.getName())) {
            throw new IllegalArgumentException("Branch name is required");
        }

        if (branch.getCity() == null || branch.getCity().getId() == null) {
            throw new IllegalArgumentException("Branch city is required");
        }

        if (!StringUtils.hasText(branch.getAddress())) {
            throw new IllegalArgumentException("Branch address is required");
        }

        validateCoordinates(branch.getLatitude(), branch.getLongitude());
    }

    private void validateCoordinates(BigDecimal latitude, BigDecimal longitude) {
        if (latitude != null && (latitude.compareTo(BigDecimal.valueOf(-90)) < 0 ||
                latitude.compareTo(BigDecimal.valueOf(90)) > 0)) {
            throw new IllegalArgumentException("Invalid latitude");
        }

        if (longitude != null && (longitude.compareTo(BigDecimal.valueOf(-180)) < 0 ||
                longitude.compareTo(BigDecimal.valueOf(180)) > 0)) {
            throw new IllegalArgumentException("Invalid longitude");
        }
    }

    private void invalidateBusinessVerification(BusinessEntity business) {
        if (business.getVerificationStatus() == BusinessVerificationStatus.VERIFIED ||
                business.getVerificationStatus() == BusinessVerificationStatus.REJECTED ||
                business.getVerificationStatus() == BusinessVerificationStatus.PENDING_REVIEW) {
            business.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);
            businessRepository.save(business);
        }
    }
}


package com.haraji.business.service.member;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.database.entity.member.BusinessMemberEntity;
import com.haraji.business.database.repository.business.BusinessRepository;
import com.haraji.business.database.repository.member.BusinessMemberRepository;
import com.haraji.common.constant.EntityType;
import com.haraji.common.exception.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BusinessMemberService {

    private final BusinessMemberRepository memberRepository;
    private final BusinessRepository businessRepository;

    public BusinessMemberService(
            BusinessMemberRepository memberRepository,
            BusinessRepository businessRepository
    ) {
        this.memberRepository = memberRepository;
        this.businessRepository = businessRepository;
    }

    /**
     * ثبت درخواست عضویت توسط کاربر
     */
    public BusinessMemberEntity requestMembership(
            Long businessId,
            Long userId
    ) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        BusinessEntity business = getBusiness(businessId);

        if (business.getCreatedByUserId().equals(userId)) {
            throw new IllegalStateException(
                    "Business owner cannot request membership in their own business"
            );
        }

        BusinessMemberEntity member = memberRepository
                .findByBusiness_IdAndUserId(businessId, userId)
                .orElse(null);

        if (member == null) {
            member = new BusinessMemberEntity();
            member.setBusiness(business);
            member.setUserId(userId);
        } else if (member.getStatus() == BusinessMemberStatus.PENDING
                || member.getStatus() == BusinessMemberStatus.ACTIVE) {
            throw new IllegalStateException(
                    "A membership request already exists"
            );
        }

        member.setRole(BusinessMemberRole.STAFF);
        member.setStatus(BusinessMemberStatus.PENDING);
        clearReviewInformation(member);

        return memberRepository.save(member);
    }

    /**
     * تأیید درخواست عضویت
     */
    public BusinessMemberEntity approveMembership(
            Long businessId,
            Long memberId,
            Long managerUserId,
            BusinessMemberRole role
    ) {
        getOwnedBusiness(businessId, managerUserId);

        BusinessMemberEntity member = getMember(businessId, memberId);

        if (member.getStatus() != BusinessMemberStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending membership requests can be approved"
            );
        }

        validateMemberRole(role);

        member.setRole(role);
        member.setStatus(BusinessMemberStatus.ACTIVE);
        member.setReviewedByUserId(managerUserId);
        member.setReviewedDate(LocalDateTime.now());
        member.setRejectionReason(null);

        return memberRepository.save(member);
    }

    /**
     * رد درخواست عضویت
     */
    public BusinessMemberEntity rejectMembership(
            Long businessId,
            Long memberId,
            Long managerUserId,
            String rejectionReason
    ) {
        getOwnedBusiness(businessId, managerUserId);

        BusinessMemberEntity member = getMember(businessId, memberId);

        if (member.getStatus() != BusinessMemberStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending membership requests can be rejected"
            );
        }

        member.setStatus(BusinessMemberStatus.REJECTED);
        member.setReviewedByUserId(managerUserId);
        member.setReviewedDate(LocalDateTime.now());
        member.setRejectionReason(rejectionReason);

        return memberRepository.save(member);
    }

    /**
     * لغو عضویت فعال توسط مالک کسب‌وکار
     */
    public BusinessMemberEntity revokeMembership(
            Long businessId,
            Long memberId,
            Long managerUserId
    ) {
        getOwnedBusiness(businessId, managerUserId);

        BusinessMemberEntity member = getMember(businessId, memberId);

        if (member.getStatus() != BusinessMemberStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active memberships can be revoked"
            );
        }

        member.setStatus(BusinessMemberStatus.REVOKED);
        member.setReviewedByUserId(managerUserId);
        member.setReviewedDate(LocalDateTime.now());

        return memberRepository.save(member);
    }

    /**
     * خروج کاربر از عضویت فعال
     */
    public BusinessMemberEntity leaveMembership(
            Long businessId,
            Long userId
    ) {
        BusinessMemberEntity member = memberRepository
                .findByBusiness_IdAndUserId(businessId, userId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_MEMBER, userId));

        if (member.getStatus() != BusinessMemberStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active memberships can be left"
            );
        }

        member.setStatus(BusinessMemberStatus.REVOKED);
        member.setReviewedByUserId(null);
        member.setReviewedDate(LocalDateTime.now());

        return memberRepository.save(member);
    }

    /**
     * تغییر نقش عضو فعال
     */
    public BusinessMemberEntity changeRole(
            Long businessId,
            Long memberId,
            Long managerUserId,
            BusinessMemberRole role
    ) {
        getOwnedBusiness(businessId, managerUserId);

        BusinessMemberEntity member = getMember(businessId, memberId);

        if (member.getStatus() != BusinessMemberStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active members can change their role"
            );
        }

        validateMemberRole(role);

        member.setRole(role);

        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public BusinessMemberEntity getById(
            Long businessId,
            Long memberId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);
        return getMember(businessId, memberId);
    }

    @Transactional(readOnly = true)
    public BusinessMemberEntity getMyMembership(
            Long businessId,
            Long userId
    ) {
        getBusiness(businessId);

        return memberRepository
                .findByBusiness_IdAndUserId(businessId, userId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_MEMBER, userId));
    }

    @Transactional(readOnly = true)
    public List<BusinessMemberEntity> getAllByBusiness(
            Long businessId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return memberRepository.findAllByBusiness_IdOrderByIdAsc(businessId);
    }

    @Transactional(readOnly = true)
    public Page<BusinessMemberEntity> getAllByBusiness(
            Long businessId,
            Long userId,
            Pageable pageable
    ) {
        getOwnedBusiness(businessId, userId);

        return memberRepository.findAllByBusiness_Id(businessId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<BusinessMemberEntity> getByStatus(
            Long businessId,
            Long userId,
            BusinessMemberStatus status,
            Pageable pageable
    ) {
        getOwnedBusiness(businessId, userId);

        return memberRepository.findAllByBusiness_IdAndStatus(
                businessId,
                status,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<BusinessMemberEntity> getByRole(
            Long businessId,
            Long userId,
            BusinessMemberRole role,
            Pageable pageable
    ) {
        getOwnedBusiness(businessId, userId);

        return memberRepository.findAllByBusiness_IdAndRole(
                businessId,
                role,
                pageable
        );
    }

    private BusinessEntity getBusiness(Long businessId) {
        return businessRepository.findById(businessId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS, businessId));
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

    private BusinessMemberEntity getMember(Long businessId, Long memberId) {
        return memberRepository.findByIdAndBusiness_Id(memberId, businessId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_MEMBER, memberId));
    }

    private void validateMemberRole(BusinessMemberRole role) {
        if (role == null || role == BusinessMemberRole.OWNER) {
            throw new IllegalArgumentException(
                    "Membership role must be MANAGER or STAFF"
            );
        }
    }

    private void clearReviewInformation(BusinessMemberEntity member) {
        member.setReviewedByUserId(null);
        member.setReviewedDate(null);
        member.setRejectionReason(null);
    }
}

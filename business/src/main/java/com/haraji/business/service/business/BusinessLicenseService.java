
package com.haraji.business.service.business;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.constant.BusinessType;
import com.haraji.business.constant.BusinessVerificationStatus;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.database.entity.business.BusinessLicenseEntity;
import com.haraji.business.database.repository.branch.BusinessBranchRepository;
import com.haraji.business.database.repository.business.BusinessLicenseRepository;
import com.haraji.business.database.repository.business.BusinessRepository;
import com.haraji.common.constant.EntityType;
import com.haraji.common.exception.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BusinessLicenseService {

    private final BusinessLicenseRepository licenseRepository;
    private final BusinessRepository businessRepository;
    private final BusinessBranchRepository branchRepository;

    public BusinessLicenseService(
            BusinessLicenseRepository licenseRepository,
            BusinessRepository businessRepository,
            BusinessBranchRepository branchRepository
    ) {
        this.licenseRepository = licenseRepository;
        this.businessRepository = businessRepository;
        this.branchRepository = branchRepository;
    }

    public BusinessLicenseEntity createForBusiness(
            Long businessId,
            Long userId,
            BusinessLicenseEntity license
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateLicense(license);

        license.setId(null);
        license.setBusiness(business);
        license.setBranch(null);
        license.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);

        if (license.isCurrent()) {
            deactivateCurrentBusinessLicense(businessId, null);
        }

        business.addLicense(license);

        return licenseRepository.save(license);
    }

    public BusinessLicenseEntity createForBranch(
            Long businessId,
            Long branchId,
            Long userId,
            BusinessLicenseEntity license
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        if (business.getBusinessType() != BusinessType.MULTI) {
            throw new IllegalStateException(
                    "Branch licenses are only allowed for multi-branch businesses"
            );
        }

        BusinessBranchEntity branch = getBranch(businessId, branchId);

        validateLicense(license);

        license.setId(null);
        license.setBusiness(null);
        license.setBranch(branch);
        license.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);

        if (license.isCurrent()) {
            deactivateCurrentBranchLicense(branchId, null);
        }

        branch.addLicense(license);

        return licenseRepository.save(license);
    }

    public BusinessLicenseEntity updateForBusiness(
            Long businessId,
            Long licenseId,
            Long userId,
            BusinessLicenseEntity updatedLicense
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessLicenseEntity license = getBusinessLicense(businessId, licenseId);

        validateLicense(updatedLicense);

        license.setLicenseNumber(updatedLicense.getLicenseNumber());
        license.setBusinessUnion(updatedLicense.getBusinessUnion());
        license.setBusinessCategory(updatedLicense.getBusinessCategory());
        license.setIssueDate(updatedLicense.getIssueDate());
        license.setExpiryDate(updatedLicense.getExpiryDate());
        license.setDocumentPath(updatedLicense.getDocumentPath());

        if (updatedLicense.isCurrent()) {
            deactivateCurrentBusinessLicense(businessId, licenseId);
        }

        license.setCurrent(updatedLicense.isCurrent());
        resetVerification(license);

        return licenseRepository.save(license);
    }

    public BusinessLicenseEntity updateForBranch(
            Long businessId,
            Long branchId,
            Long licenseId,
            Long userId,
            BusinessLicenseEntity updatedLicense
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        if (business.getBusinessType() != BusinessType.MULTI) {
            throw new IllegalStateException(
                    "Branch licenses are only allowed for multi-branch businesses"
            );
        }

        getBranch(businessId, branchId);

        BusinessLicenseEntity license = getBranchLicense(branchId, licenseId);

        validateLicense(updatedLicense);

        license.setLicenseNumber(updatedLicense.getLicenseNumber());
        license.setBusinessUnion(updatedLicense.getBusinessUnion());
        license.setBusinessCategory(updatedLicense.getBusinessCategory());
        license.setIssueDate(updatedLicense.getIssueDate());
        license.setExpiryDate(updatedLicense.getExpiryDate());
        license.setDocumentPath(updatedLicense.getDocumentPath());

        if (updatedLicense.isCurrent()) {
            deactivateCurrentBranchLicense(branchId, licenseId);
        }

        license.setCurrent(updatedLicense.isCurrent());
        resetVerification(license);

        return licenseRepository.save(license);
    }

    @Transactional(readOnly = true)
    public BusinessLicenseEntity getById(Long licenseId) {
        return licenseRepository.findById(licenseId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_LICENSE, licenseId));
    }

    @Transactional(readOnly = true)
    public BusinessLicenseEntity getByBusiness(
            Long businessId,
            Long licenseId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);
        return getBusinessLicense(businessId, licenseId);
    }

    @Transactional(readOnly = true)
    public BusinessLicenseEntity getByBranch(
            Long businessId,
            Long branchId,
            Long licenseId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);
        getBranch(businessId, branchId);
        return getBranchLicense(branchId, licenseId);
    }

    @Transactional(readOnly = true)
    public List<BusinessLicenseEntity> getAllByBusiness(
            Long businessId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return licenseRepository.findAllByBusiness_IdOrderByIdDesc(businessId);
    }

    @Transactional(readOnly = true)
    public List<BusinessLicenseEntity> getAllByBranch(
            Long businessId,
            Long branchId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);
        getBranch(businessId, branchId);

        return licenseRepository.findAllByBranch_IdOrderByIdDesc(branchId);
    }

    @Transactional(readOnly = true)
    public BusinessLicenseEntity getCurrentByBusiness(
            Long businessId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return licenseRepository.findByBusiness_IdAndCurrentTrue(businessId)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public BusinessLicenseEntity getCurrentByBranch(
            Long businessId,
            Long branchId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);
        getBranch(businessId, branchId);

        return licenseRepository.findByBranch_IdAndCurrentTrue(branchId)
                .orElse(null);
    }

    public void deactivateCurrentForBusiness(Long businessId, Long userId) {
        getOwnedBusiness(businessId, userId);
        deactivateCurrentBusinessLicense(businessId, null);
    }

    public void deactivateCurrentForBranch(
            Long businessId,
            Long branchId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);
        getBranch(businessId, branchId);
        deactivateCurrentBranchLicense(branchId, null);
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
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_BRANCH, branchId));
    }

    private BusinessLicenseEntity getBusinessLicense(Long businessId, Long licenseId) {
        return licenseRepository.findByIdAndBusiness_Id(licenseId, businessId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_LICENSE, licenseId));
    }

    private BusinessLicenseEntity getBranchLicense(Long branchId, Long licenseId) {
        return licenseRepository.findByIdAndBranch_Id(licenseId, branchId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_LICENSE, licenseId));
    }

    private void validateLicense(BusinessLicenseEntity license) {
        if (license == null) {
            throw new IllegalArgumentException("License information is required");
        }

        if (license.getIssueDate() != null
                && license.getExpiryDate() != null
                && license.getExpiryDate().isBefore(license.getIssueDate())) {
            throw new IllegalArgumentException(
                    "License expiry date cannot be before issue date"
            );
        }
    }

    private void resetVerification(BusinessLicenseEntity license) {
        license.setVerificationStatus(BusinessVerificationStatus.UNVERIFIED);
        license.setReviewedByUserId(null);
        license.setReviewedDate(null);
        license.setRejectionReason(null);
    }

    private void deactivateCurrentBusinessLicense(
            Long businessId,
            Long excludedLicenseId
    ) {
        licenseRepository.findByBusiness_IdAndCurrentTrue(businessId)
                .filter(license -> !license.getId().equals(excludedLicenseId))
                .ifPresent(license -> {
                    license.setCurrent(false);
                    licenseRepository.save(license);
                });
    }

    private void deactivateCurrentBranchLicense(
            Long branchId,
            Long excludedLicenseId
    ) {
        licenseRepository.findByBranch_IdAndCurrentTrue(branchId)
                .filter(license -> !license.getId().equals(excludedLicenseId))
                .ifPresent(license -> {
                    license.setCurrent(false);
                    licenseRepository.save(license);
                });
    }
}

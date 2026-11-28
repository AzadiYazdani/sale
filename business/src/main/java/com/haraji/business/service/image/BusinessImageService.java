
package com.haraji.business.service.image;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.constant.BusinessType;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.database.entity.image.BusinessImageEntity;
import com.haraji.business.database.repository.branch.BusinessBranchRepository;
import com.haraji.business.database.repository.business.BusinessRepository;
import com.haraji.business.database.repository.image.BusinessImageRepository;
import com.haraji.common.constant.EntityType;
import com.haraji.common.exception.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BusinessImageService {

    private final BusinessImageRepository imageRepository;
    private final BusinessRepository businessRepository;
    private final BusinessBranchRepository branchRepository;

    public BusinessImageService(
            BusinessImageRepository imageRepository,
            BusinessRepository businessRepository,
            BusinessBranchRepository branchRepository
    ) {
        this.imageRepository = imageRepository;
        this.businessRepository = businessRepository;
        this.branchRepository = branchRepository;
    }

    public BusinessImageEntity createForBusiness(
            Long businessId,
            Long userId,
            BusinessImageEntity image
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateImage(image);

        image.setId(null);
        image.assignToBusiness(business);
        image.setActive(true);

        if (image.isPrimary()) {
            deactivatePrimaryBusinessImage(businessId, null);
        }

        business.addImage(image);

        return imageRepository.save(image);
    }

    public BusinessImageEntity createForBranch(
            Long businessId,
            Long branchId,
            Long userId,
            BusinessImageEntity image
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        BusinessBranchEntity branch = getBranch(businessId, branchId);

        validateImage(image);

        image.setId(null);
        image.assignToBranch(branch);
        image.setActive(true);

        if (image.isPrimary()) {
            deactivatePrimaryBranchImage(branchId, null);
        }

        branch.addImage(image);

        return imageRepository.save(image);
    }

    public BusinessImageEntity updateForBusiness(
            Long businessId,
            Long imageId,
            Long userId,
            BusinessImageEntity updatedImage
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessImageEntity image = getBusinessImage(businessId, imageId);

        validateImage(updatedImage);
        validatePrimaryImage(image, updatedImage);

        updateImageInformation(image, updatedImage);

        if (updatedImage.isPrimary()) {
            deactivatePrimaryBusinessImage(businessId, imageId);
        }

        image.setPrimary(updatedImage.isPrimary());

        return imageRepository.save(image);
    }

    public BusinessImageEntity updateForBranch(
            Long businessId,
            Long branchId,
            Long imageId,
            Long userId,
            BusinessImageEntity updatedImage
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        BusinessImageEntity image = getBranchImage(branchId, imageId);

        validateImage(updatedImage);
        validatePrimaryImage(image, updatedImage);

        updateImageInformation(image, updatedImage);

        if (updatedImage.isPrimary()) {
            deactivatePrimaryBranchImage(branchId, imageId);
        }

        image.setPrimary(updatedImage.isPrimary());

        return imageRepository.save(image);
    }

    @Transactional(readOnly = true)
    public BusinessImageEntity getByBusiness(
            Long businessId,
            Long imageId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return getBusinessImage(businessId, imageId);
    }

    @Transactional(readOnly = true)
    public BusinessImageEntity getByBranch(
            Long businessId,
            Long branchId,
            Long imageId,
            Long userId
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        return getBranchImage(branchId, imageId);
    }

    @Transactional(readOnly = true)
    public List<BusinessImageEntity> getActiveByBusiness(
            Long businessId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return imageRepository.findAllByBusiness_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(businessId);
    }

    @Transactional(readOnly = true)
    public List<BusinessImageEntity> getActiveByBranch(
            Long businessId,
            Long branchId,
            Long userId
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        return imageRepository.findAllByBranch_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(branchId);
    }

    @Transactional(readOnly = true)
    public BusinessImageEntity getPrimaryByBusiness(
            Long businessId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return imageRepository.findByBusiness_IdAndPrimaryTrueAndActiveTrue(businessId)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public BusinessImageEntity getPrimaryByBranch(
            Long businessId,
            Long branchId,
            Long userId
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        return imageRepository.findByBranch_IdAndPrimaryTrueAndActiveTrue(branchId)
                .orElse(null);
    }

    public BusinessImageEntity setPrimaryForBusiness(
            Long businessId,
            Long imageId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessImageEntity image = getBusinessImage(businessId, imageId);

        if (!image.isActive()) {
            throw new IllegalStateException("An inactive image cannot be set as primary");
        }

        deactivatePrimaryBusinessImage(businessId, imageId);

        image.setPrimary(true);

        return imageRepository.save(image);
    }

    public BusinessImageEntity setPrimaryForBranch(
            Long businessId,
            Long branchId,
            Long imageId,
            Long userId
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        BusinessImageEntity image = getBranchImage(branchId, imageId);

        if (!image.isActive()) {
            throw new IllegalStateException("An inactive image cannot be set as primary");
        }

        deactivatePrimaryBranchImage(branchId, imageId);

        image.setPrimary(true);

        return imageRepository.save(image);
    }

    public BusinessImageEntity deactivateForBusiness(
            Long businessId,
            Long imageId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);
        BusinessImageEntity image = getBusinessImage(businessId, imageId);
        image.deactivate();
        return imageRepository.save(image);
    }

    public BusinessImageEntity deactivateForBranch(
            Long businessId,
            Long branchId,
            Long imageId,
            Long userId
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        BusinessImageEntity image = getBranchImage(branchId, imageId);

        image.setPrimary(false);
        image.setActive(false);

        return imageRepository.save(image);
    }

    public BusinessImageEntity activateForBusiness(
            Long businessId,
            Long imageId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessImageEntity image = getBusinessImage(businessId, imageId);

        if (!image.isActive()) {
            image.setPrimary(false);
            image.setActive(true);
        }

        return imageRepository.save(image);
    }

    public BusinessImageEntity activateForBranch(
            Long businessId,
            Long branchId,
            Long imageId,
            Long userId
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        BusinessImageEntity image = getBranchImage(branchId, imageId);

        if (!image.isActive()) {
            image.setPrimary(false);
            image.setActive(true);
        }

        return imageRepository.save(image);
    }

    private void deactivatePrimaryBusinessImage(
            Long businessId,
            Long excludedImageId
    ) {
        imageRepository.findByBusiness_IdAndPrimaryTrueAndActiveTrue(businessId)
                .filter(image -> excludedImageId == null || !image.getId().equals(excludedImageId))
                .ifPresent(image -> {
                    image.setPrimary(false);
                    imageRepository.saveAndFlush(image);
                });
    }

    private void deactivatePrimaryBranchImage(
            Long branchId,
            Long excludedImageId
    ) {
        imageRepository.findByBranch_IdAndPrimaryTrueAndActiveTrue(branchId)
                .filter(image -> excludedImageId == null || !image.getId().equals(excludedImageId))
                .ifPresent(image -> {
                    image.setPrimary(false);
                    imageRepository.saveAndFlush(image);
                });
    }

    private void updateImageInformation(
            BusinessImageEntity image,
            BusinessImageEntity updatedImage
    ) {
        image.setFilePath(updatedImage.getFilePath());
        image.setOriginalFileName(updatedImage.getOriginalFileName());
        image.setContentType(updatedImage.getContentType());
        image.setFileSize(updatedImage.getFileSize());
        image.setAltText(updatedImage.getAltText());
        image.setDisplayOrder(updatedImage.getDisplayOrder());
    }

    private void validatePrimaryImage(
            BusinessImageEntity currentImage,
            BusinessImageEntity updatedImage
    ) {
        if (updatedImage.isPrimary() && !currentImage.isActive()) {
            throw new IllegalStateException("An inactive image cannot be set as primary");
        }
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

    private BusinessImageEntity getBusinessImage(Long businessId, Long imageId) {
        return imageRepository.findByIdAndBusiness_Id(imageId, businessId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_IMAGE, imageId));
    }

    private BusinessImageEntity getBranchImage(Long branchId, Long imageId) {
        return imageRepository.findByIdAndBranch_Id(imageId, branchId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_IMAGE, imageId));
    }

    private void validateMultiBranchBusiness(BusinessEntity business) {
        if (business.getBusinessType() != BusinessType.MULTI) {
            throw new IllegalStateException("Branch images are only allowed for multi-branch businesses");
        }
    }

    private void validateImage(BusinessImageEntity image) {
        if (image == null) {
            throw new IllegalArgumentException("Image information is required");
        }

        if (image.getFilePath() == null || image.getFilePath().isBlank()) {
            throw new IllegalArgumentException("Image file path is required");
        }

        if (image.getFileSize() != null && image.getFileSize() < 0) {
            throw new IllegalArgumentException("Invalid image file size");
        }
    }
}

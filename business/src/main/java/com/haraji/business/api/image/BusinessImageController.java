
package com.haraji.business.api.image;

import com.haraji.business.database.entity.image.BusinessImageEntity;
import com.haraji.business.mapper.image.BusinessImageMapper;
import com.haraji.business.service.image.BusinessImageService;
import com.haraji.business.service.image.BusinessImageStorageService;
import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/businesses/{businessId}")
public class BusinessImageController {

    private static final Logger log = LoggerFactory.getLogger(BusinessImageController.class);

    private final BusinessImageService imageService;
    private final BusinessImageStorageService storageService;
    private final BusinessImageMapper imageMapper;

    public BusinessImageController(BusinessImageService imageService, BusinessImageStorageService storageService, BusinessImageMapper imageMapper) {
        this.imageService = imageService;
        this.storageService = storageService;
        this.imageMapper = imageMapper;
    }

    // -------------------------------------------------------------------------
    // Business images
    // -------------------------------------------------------------------------

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BusinessImageResponse> uploadForBusiness(
            @PathVariable Long businessId,
            @Valid @ModelAttribute BusinessImageUploadRequest request,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageStorageService.StoredImage storedImage = storageService.store(file);
        BusinessImageEntity image = getBusinessImageEntity(request, storedImage);
        BusinessImageEntity savedImage = saveBusinessImage(businessId, userId, image, storedImage);

        return ResponseEntity.status(HttpStatus.CREATED).body(imageMapper.toResponse(savedImage));
    }

    @PutMapping("/images/{imageId}")
    public ResponseEntity<BusinessImageResponse> updateForBusiness(
            @PathVariable Long businessId,
            @PathVariable Long imageId,
            @Valid @RequestBody BusinessImageUpdateRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity currentImage = imageService.getByBusiness(businessId, imageId, userId);
        BusinessImageEntity updatedImage = getBusinessImageEntity(request, currentImage);
        BusinessImageEntity savedImage = imageService.updateForBusiness(businessId, imageId, userId, updatedImage);

        return ResponseEntity.ok(imageMapper.toResponse(savedImage));
    }

    @PutMapping(value = "/images/{imageId}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BusinessImageResponse> replaceBusinessImageFile(
            @PathVariable Long businessId,
            @PathVariable Long imageId,
            @Valid @ModelAttribute BusinessImageUpdateRequest request,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity currentImage = imageService.getByBusiness(businessId, imageId, userId);
        String oldFilePath = currentImage.getFilePath();

        BusinessImageStorageService.StoredImage storedImage = storageService.store(file);
        BusinessImageEntity updatedImage = getBusinessImageEntity(request, currentImage, storedImage);
        BusinessImageEntity savedImage = updateBusinessImage(businessId, imageId, userId, updatedImage, storedImage);

        deleteOldImageFile(oldFilePath);

        return ResponseEntity.ok(imageMapper.toResponse(savedImage));
    }

    @GetMapping("/images")
    public ResponseEntity<List<BusinessImageResponse>> getActiveBusinessImages(
            @PathVariable Long businessId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        List<BusinessImageResponse> images = imageService.getActiveByBusiness(businessId, userId).stream()
                .map(imageMapper::toResponse)
                .toList();

        return ResponseEntity.ok(images);
    }

    @GetMapping("/images/{imageId}")
    public ResponseEntity<BusinessImageResponse> getBusinessImage(
            @PathVariable Long businessId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.getByBusiness(businessId, imageId, userId);
        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    @GetMapping("/images/{imageId}/file")
    public ResponseEntity<byte[]> getBusinessImageFile(
            @PathVariable Long businessId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.getByBusiness(businessId, imageId, userId);
        return buildImageResponse(image);
    }

    @GetMapping("/images/primary")
    public ResponseEntity<BusinessImageResponse> getPrimaryBusinessImage(
            @PathVariable Long businessId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.getPrimaryByBusiness(businessId, userId);

        if (image == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    @PutMapping("/images/{imageId}/primary")
    public ResponseEntity<BusinessImageResponse> setPrimaryBusinessImage(
            @PathVariable Long businessId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.setPrimaryForBusiness(businessId, imageId, userId);
        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    @PutMapping("/images/{imageId}/deactivate")
    public ResponseEntity<BusinessImageResponse> deactivateBusinessImage(
            @PathVariable Long businessId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.deactivateForBusiness(businessId, imageId, userId);
        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    @PutMapping("/images/{imageId}/activate")
    public ResponseEntity<BusinessImageResponse> activateBusinessImage(
            @PathVariable Long businessId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.activateForBusiness(businessId, imageId, userId);
        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    // -------------------------------------------------------------------------
    // Branch images
    // -------------------------------------------------------------------------

    @PostMapping(value = "/branches/{branchId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BusinessImageResponse> uploadForBranch(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @Valid @ModelAttribute BusinessImageUploadRequest request,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageStorageService.StoredImage storedImage = storageService.store(file);
        BusinessImageEntity image = getBusinessImageEntity(request, storedImage);
        BusinessImageEntity savedImage = saveBranchImage(businessId, branchId, userId, image, storedImage);

        return ResponseEntity.status(HttpStatus.CREATED).body(imageMapper.toResponse(savedImage));
    }

    @PutMapping("/branches/{branchId}/images/{imageId}")
    public ResponseEntity<BusinessImageResponse> updateForBranch(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @PathVariable Long imageId,
            @Valid @RequestBody BusinessImageUpdateRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity currentImage = imageService.getByBranch(businessId, branchId, imageId, userId);
        BusinessImageEntity updatedImage = getBusinessImageEntity(request, currentImage);
        BusinessImageEntity savedImage = imageService.updateForBranch(businessId, branchId, imageId, userId, updatedImage);

        return ResponseEntity.ok(imageMapper.toResponse(savedImage));
    }

    @PutMapping(value = "/branches/{branchId}/images/{imageId}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BusinessImageResponse> replaceBranchImageFile(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @PathVariable Long imageId,
            @Valid @ModelAttribute BusinessImageUpdateRequest request,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity currentImage = imageService.getByBranch(businessId, branchId, imageId, userId);
        String oldFilePath = currentImage.getFilePath();

        BusinessImageStorageService.StoredImage storedImage = storageService.store(file);
        BusinessImageEntity updatedImage = getBusinessImageEntity(request, currentImage, storedImage);
        BusinessImageEntity savedImage = updateBranchImage(businessId, branchId, imageId, userId, updatedImage, storedImage);

        deleteOldImageFile(oldFilePath);

        return ResponseEntity.ok(imageMapper.toResponse(savedImage));
    }

    @GetMapping("/branches/{branchId}/images")
    public ResponseEntity<List<BusinessImageResponse>> getActiveBranchImages(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        List<BusinessImageResponse> images = imageService.getActiveByBranch(businessId, branchId, userId).stream()
                .map(imageMapper::toResponse)
                .toList();

        return ResponseEntity.ok(images);
    }

    @GetMapping("/branches/{branchId}/images/{imageId}")
    public ResponseEntity<BusinessImageResponse> getBranchImage(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.getByBranch(businessId, branchId, imageId, userId);
        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    @GetMapping("/branches/{branchId}/images/{imageId}/file")
    public ResponseEntity<byte[]> getBranchImageFile(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.getByBranch(businessId, branchId, imageId, userId);
        return buildImageResponse(image);
    }

    @GetMapping("/branches/{branchId}/images/primary")
    public ResponseEntity<BusinessImageResponse> getPrimaryBranchImage(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.getPrimaryByBranch(businessId, branchId, userId);

        if (image == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    @PutMapping("/branches/{branchId}/images/{imageId}/primary")
    public ResponseEntity<BusinessImageResponse> setPrimaryBranchImage(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.setPrimaryForBranch(businessId, branchId, imageId, userId);
        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    @PutMapping("/branches/{branchId}/images/{imageId}/deactivate")
    public ResponseEntity<BusinessImageResponse> deactivateBranchImage(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.deactivateForBranch(businessId, branchId, imageId, userId);
        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    @PutMapping("/branches/{branchId}/images/{imageId}/activate")
    public ResponseEntity<BusinessImageResponse> activateBranchImage(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessImageEntity image = imageService.activateForBranch(businessId, branchId, imageId, userId);
        return ResponseEntity.ok(imageMapper.toResponse(image));
    }

    // -------------------------------------------------------------------------
    // Entity conversion methods
    // -------------------------------------------------------------------------

    @Nonnull
    private static BusinessImageEntity getBusinessImageEntity(BusinessImageUpdateRequest request, BusinessImageEntity currentImage) {
        BusinessImageEntity updatedImage = new BusinessImageEntity();
        updatedImage.setFilePath(currentImage.getFilePath());
        updatedImage.setOriginalFileName(currentImage.getOriginalFileName());
        updatedImage.setContentType(currentImage.getContentType());
        updatedImage.setFileSize(currentImage.getFileSize());
        updatedImage.setAltText(request.altText());
        updatedImage.setDisplayOrder(request.displayOrder());
        updatedImage.setPrimary(currentImage.isPrimary());

        return updatedImage;
    }

    @Nonnull
    private static BusinessImageEntity getBusinessImageEntity(BusinessImageUploadRequest request, BusinessImageStorageService.StoredImage storedImage) {
        BusinessImageEntity image = new BusinessImageEntity();
        image.setFilePath(storedImage.fileName());
        image.setOriginalFileName(storedImage.originalFileName());
        image.setContentType(storedImage.contentType());
        image.setFileSize(storedImage.fileSize());
        image.setAltText(request.altText());
        image.setDisplayOrder(request.displayOrder());

        return image;
    }

    @Nonnull
    private static BusinessImageEntity getBusinessImageEntity(BusinessImageUpdateRequest request, BusinessImageEntity currentImage, BusinessImageStorageService.StoredImage storedImage) {
        BusinessImageEntity updatedImage = getBusinessImageEntity(request, currentImage);
        updatedImage.setFilePath(storedImage.fileName());
        updatedImage.setOriginalFileName(storedImage.originalFileName());
        updatedImage.setContentType(storedImage.contentType());
        updatedImage.setFileSize(storedImage.fileSize());

        return updatedImage;
    }

    // -------------------------------------------------------------------------
    // Image persistence and file cleanup
    // -------------------------------------------------------------------------

    private BusinessImageEntity saveBusinessImage(Long businessId, Long userId, BusinessImageEntity image, BusinessImageStorageService.StoredImage storedImage) {
        try {
            return imageService.createForBusiness(businessId, userId, image);
        } catch (RuntimeException e) {
            deleteNewImageFile(storedImage.fileName(), e);
            throw e;
        }
    }

    private BusinessImageEntity saveBranchImage(Long businessId, Long branchId, Long userId, BusinessImageEntity image, BusinessImageStorageService.StoredImage storedImage) {
        try {
            return imageService.createForBranch(businessId, branchId, userId, image);
        } catch (RuntimeException e) {
            deleteNewImageFile(storedImage.fileName(), e);
            throw e;
        }
    }

    private BusinessImageEntity updateBusinessImage(Long businessId, Long imageId, Long userId, BusinessImageEntity image, BusinessImageStorageService.StoredImage storedImage) {
        try {
            return imageService.updateForBusiness(businessId, imageId, userId, image);
        } catch (RuntimeException e) {
            deleteNewImageFile(storedImage.fileName(), e);
            throw e;
        }
    }

    private BusinessImageEntity updateBranchImage(Long businessId, Long branchId, Long imageId, Long userId, BusinessImageEntity image, BusinessImageStorageService.StoredImage storedImage) {
        try {
            return imageService.updateForBranch(businessId, branchId, imageId, userId, image);
        } catch (RuntimeException e) {
            deleteNewImageFile(storedImage.fileName(), e);
            throw e;
        }
    }

    private void deleteNewImageFile(String fileName, RuntimeException originalException) {
        try {
            storageService.delete(fileName);
        } catch (RuntimeException cleanupException) {
            originalException.addSuppressed(cleanupException);
            log.error("Could not delete uploaded image file: {}", fileName, cleanupException);
        }
    }

    private void deleteOldImageFile(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return;
        }

        try {
            storageService.delete(fileName);
        } catch (RuntimeException e) {
            log.error("Could not delete replaced image file: {}", fileName, e);
        }
    }

    // -------------------------------------------------------------------------
    // Common methods
    // -------------------------------------------------------------------------

    private ResponseEntity<byte[]> buildImageResponse(BusinessImageEntity image) {
        byte[] content = storageService.load(image.getFilePath());

        MediaType mediaType;

        try {
            mediaType = MediaType.parseMediaType(image.getContentType());
        } catch (RuntimeException e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        ContentDisposition contentDisposition = ContentDisposition.inline()
                .filename(image.getFilePath(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(content.length)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .body(content);
    }
}

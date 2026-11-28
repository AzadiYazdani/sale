
package com.haraji.business.api.license;

import com.haraji.baseinfo.database.entity.business.BusinessCategoryEntity;
import com.haraji.baseinfo.database.entity.business.BusinessUnionEntity;
import com.haraji.business.database.entity.business.BusinessLicenseEntity;
import com.haraji.business.dto.license.request.BusinessLicenseCreateRequest;
import com.haraji.business.mapper.license.BusinessLicenseMapper;
import com.haraji.business.service.business.BusinessLicenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses/{businessId}")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class BusinessLicenseController {

    private final BusinessLicenseService licenseService;
    private final BusinessLicenseMapper licenseMapper;

    @PostMapping("/license")
    @Operation(summary = "ثبت پروانه کسب‌وکار")
    public ResponseEntity<BusinessLicenseResponse> createForBusiness(
            @PathVariable Long businessId,
            @Valid @RequestBody BusinessLicenseCreateRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessLicenseEntity license = toEntity(request);
        BusinessLicenseEntity savedLicense = licenseService.createForBusiness(businessId, userId, license);
        return ResponseEntity.status(HttpStatus.CREATED).body(licenseMapper.toResponse(savedLicense));
    }

    @PutMapping("/license/{licenseId}")
    @Operation(summary = "ویرایش پروانه کسب‌وکار")
    public ResponseEntity<BusinessLicenseResponse> updateForBusiness(
            @PathVariable Long businessId,
            @PathVariable Long licenseId,
            @Valid @RequestBody BusinessLicenseUpdateRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessLicenseEntity license = toEntity(request);
        BusinessLicenseEntity updatedLicense = licenseService.updateForBusiness(businessId, licenseId, userId, license);
        return ResponseEntity.ok(licenseMapper.toResponse(updatedLicense));
    }

    @GetMapping("/licenses")
    @Operation(summary = "دریافت تمام پروانه‌های کسب‌وکار")
    public ResponseEntity<List<BusinessLicenseResponse>> getAllByBusiness(
            @PathVariable Long businessId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        List<BusinessLicenseResponse> responses = licenseService.getAllByBusiness(businessId, userId).stream()
                .map(licenseMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/license/{licenseId}")
    @Operation(summary = "دریافت یک پروانه کسب‌وکار")
    public ResponseEntity<BusinessLicenseResponse> getByBusiness(
            @PathVariable Long businessId,
            @PathVariable Long licenseId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessLicenseEntity license = licenseService.getByBusiness(businessId, licenseId, userId);
        return ResponseEntity.ok(licenseMapper.toResponse(license));
    }

    @GetMapping("/license/current")
    @Operation(summary = "دریافت پروانه جاری کسب‌وکار")
    public ResponseEntity<BusinessLicenseResponse> getCurrentByBusiness(
            @PathVariable Long businessId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessLicenseEntity license = licenseService.getCurrentByBusiness(businessId, userId);
        return license == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(licenseMapper.toResponse(license));
    }

    @DeleteMapping("/license/current")
    @Operation(summary = "غیرفعال‌کردن پروانه جاری کسب‌وکار")
    public ResponseEntity<Void> deactivateCurrentForBusiness(
            @PathVariable Long businessId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        licenseService.deactivateCurrentForBusiness(businessId, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/branches/{branchId}/license")
    @Operation(summary = "ثبت پروانه شعبه")
    public ResponseEntity<BusinessLicenseResponse> createForBranch(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @Valid @RequestBody BusinessLicenseCreateRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessLicenseEntity license = toEntity(request);
        BusinessLicenseEntity savedLicense = licenseService.createForBranch(businessId, branchId, userId, license);
        return ResponseEntity.status(HttpStatus.CREATED).body(licenseMapper.toResponse(savedLicense));
    }

    @PutMapping("/branches/{branchId}/license/{licenseId}")
    @Operation(summary = "ویرایش پروانه شعبه")
    public ResponseEntity<BusinessLicenseResponse> updateForBranch(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @PathVariable Long licenseId,
            @Valid @RequestBody BusinessLicenseUpdateRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessLicenseEntity license = toEntity(request);
        BusinessLicenseEntity updatedLicense = licenseService.updateForBranch(businessId, branchId, licenseId, userId, license);
        return ResponseEntity.ok(licenseMapper.toResponse(updatedLicense));
    }

    @GetMapping("/branches/{branchId}/licenses")
    @Operation(summary = "دریافت تمام پروانه‌های شعبه")
    public ResponseEntity<List<BusinessLicenseResponse>> getAllByBranch(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        List<BusinessLicenseResponse> responses = licenseService.getAllByBranch(businessId, branchId, userId).stream()
                .map(licenseMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/branches/{branchId}/license/{licenseId}")
    @Operation(summary = "دریافت یک پروانه شعبه")
    public ResponseEntity<BusinessLicenseResponse> getByBranch(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @PathVariable Long licenseId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessLicenseEntity license = licenseService.getByBranch(businessId, branchId, licenseId, userId);
        return ResponseEntity.ok(licenseMapper.toResponse(license));
    }

    @GetMapping("/branches/{branchId}/license/current")
    @Operation(summary = "دریافت پروانه جاری شعبه")
    public ResponseEntity<BusinessLicenseResponse> getCurrentByBranch(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        BusinessLicenseEntity license = licenseService.getCurrentByBranch(businessId, branchId, userId);
        return license == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(licenseMapper.toResponse(license));
    }

    @DeleteMapping("/branches/{branchId}/license/current")
    @Operation(summary = "غیرفعال‌کردن پروانه جاری شعبه")
    public ResponseEntity<Void> deactivateCurrentForBranch(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        licenseService.deactivateCurrentForBranch(businessId, branchId, userId);
        return ResponseEntity.noContent().build();
    }

    private BusinessLicenseEntity toEntity(BusinessLicenseCreateRequest request) {
        BusinessLicenseEntity license = new BusinessLicenseEntity();
        license.setLicenseNumber(request.licenseNumber());
        license.setBusinessUnion(toBusinessUnion(request.businessUnionId()));
        license.setBusinessCategory(toBusinessCategory(request.businessCategoryId()));
        license.setIssueDate(request.issueDate());
        license.setExpiryDate(request.expiryDate());
        return license;
    }

    private BusinessLicenseEntity toEntity(BusinessLicenseUpdateRequest request) {
        BusinessLicenseEntity license = new BusinessLicenseEntity();
        license.setLicenseNumber(request.licenseNumber());
        license.setBusinessUnion(toBusinessUnion(request.businessUnionId()));
        license.setBusinessCategory(toBusinessCategory(request.businessCategoryId()));
        license.setIssueDate(request.issueDate());
        license.setExpiryDate(request.expiryDate());
        return license;
    }

    private BusinessUnionEntity toBusinessUnion(Long id) {
        if (id == null) {
            return null;
        }

        BusinessUnionEntity union = new BusinessUnionEntity();
        union.setId(id);
        return union;
    }

    private BusinessCategoryEntity toBusinessCategory(Long id) {
        if (id == null) {
            return null;
        }

        BusinessCategoryEntity category = new BusinessCategoryEntity();
        category.setId(id);
        return category;
    }
}

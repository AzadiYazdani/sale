
package com.haraji.business.api.branch;

import com.haraji.baseinfo.database.entity.location.CityEntity;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import com.haraji.business.mapper.branch.BusinessBranchMapper;
import com.haraji.business.service.branch.BusinessBranchService;
import com.haraji.business.service.business.BusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses/{businessId}/branches")
@RequiredArgsConstructor
@Tag(
        name = "Business Branches",
        description = "مدیریت شعب کسب‌وکارهای چندشعبه‌ای"
)
@SecurityRequirement(name = "bearerAuth")
public class BusinessBranchController {

    private final BusinessBranchService branchService;
    private final BusinessService businessService;
    private final BusinessBranchMapper branchMapper;

    @PostMapping
    @Operation(
            summary = "ثبت شعبه",
            description = "ثبت شعبه جدید برای یک کسب‌وکار چندشعبه‌ای"
    )
    public ResponseEntity<BusinessBranchResponse> create(
            @Parameter(description = "شناسه کسب‌وکار", example = "10")
            @PathVariable Long businessId,
            @Valid @RequestBody BusinessBranchCreateRequest request,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        BusinessBranchEntity branch = new BusinessBranchEntity();
        branch.setName(request.name());
        branch.setCity(createCityReference(request.cityId()));
        branch.setAddress(request.address());
        branch.setPostalCode(request.postalCode());
        branch.setTelephone(request.telephone());
        branch.setMobile(request.mobile());
        branch.setManagerName(request.managerName());
        branch.setLatitude(request.latitude());
        branch.setLongitude(request.longitude());

        BusinessBranchEntity savedBranch = branchService.create(
                businessId,
                userId,
                branch
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(branchMapper.toResponse(savedBranch));
    }

    @PutMapping("/{branchId}")
    @Operation(
            summary = "ویرایش شعبه",
            description = "ویرایش اطلاعات یک شعبه متعلق به کاربر جاری"
    )
    public ResponseEntity<BusinessBranchResponse> update(
            @Parameter(description = "شناسه کسب‌وکار", example = "10")
            @PathVariable Long businessId,

            @Parameter(description = "شناسه شعبه", example = "20")
            @PathVariable Long branchId,

            @Valid @RequestBody BusinessBranchUpdateRequest request,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        BusinessBranchEntity updatedBranch = new BusinessBranchEntity();
        updatedBranch.setName(request.name());
        updatedBranch.setCity(createCityReference(request.cityId()));
        updatedBranch.setAddress(request.address());
        updatedBranch.setPostalCode(request.postalCode());
        updatedBranch.setTelephone(request.telephone());
        updatedBranch.setMobile(request.mobile());
        updatedBranch.setManagerName(request.managerName());
        updatedBranch.setLatitude(request.latitude());
        updatedBranch.setLongitude(request.longitude());

        BusinessBranchEntity branch = branchService.update(
                businessId,
                branchId,
                userId,
                updatedBranch
        );

        return ResponseEntity.ok(branchMapper.toResponse(branch));
    }

    @GetMapping
    @Operation(
            summary = "فهرست شعب",
            description = "دریافت فهرست تمام شعب کسب‌وکار"
    )
    public ResponseEntity<List<BusinessBranchSummaryResponse>> getByBusiness(
            @Parameter(description = "شناسه کسب‌وکار", example = "10")
            @PathVariable Long businessId,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        businessService.getByIdAndOwner(businessId, userId);

        List<BusinessBranchSummaryResponse> result = branchService
                .getByBusiness(businessId)
                .stream()
                .map(branchMapper::toSummaryResponse)
                .toList();

        return ResponseEntity.ok(result);
    }

    @GetMapping("/active")
    @Operation(
            summary = "فهرست شعب فعال",
            description = "دریافت فهرست صفحه‌بندی‌شده شعب فعال کسب‌وکار"
    )
    public ResponseEntity<Page<BusinessBranchSummaryResponse>> getActiveByBusiness(
            @Parameter(description = "شناسه کسب‌وکار", example = "10")
            @PathVariable Long businessId,

            @PageableDefault(size = 20, sort = "id")
            Pageable pageable,

            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        businessService.getByIdAndOwner(businessId, userId);

        Page<BusinessBranchSummaryResponse> result = branchService
                .getActiveByBusiness(businessId, pageable)
                .map(branchMapper::toSummaryResponse);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{branchId}")
    @Operation(
            summary = "مشاهده اطلاعات شعبه",
            description = "دریافت اطلاعات کامل یک شعبه متعلق به کاربر جاری"
    )
    public ResponseEntity<BusinessBranchResponse> getById(
            @Parameter(description = "شناسه کسب‌وکار", example = "10")
            @PathVariable Long businessId,

            @Parameter(description = "شناسه شعبه", example = "20")
            @PathVariable Long branchId,

            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        businessService.getByIdAndOwner(businessId, userId);

        BusinessBranchEntity branch = branchService.getByIdAndBusiness(
                businessId,
                branchId
        );

        return ResponseEntity.ok(branchMapper.toResponse(branch));
    }

    @PatchMapping("/{branchId}/deactivate")
    @Operation(
            summary = "غیرفعال‌کردن شعبه",
            description = "غیرفعال‌کردن یک شعبه متعلق به کاربر جاری"
    )
    public ResponseEntity<BusinessBranchResponse> deactivate(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        BusinessBranchEntity branch = branchService.deactivate(
                businessId,
                branchId,
                userId
        );

        return ResponseEntity.ok(branchMapper.toResponse(branch));
    }

    @PatchMapping("/{branchId}/activate")
    @Operation(
            summary = "فعال‌کردن شعبه",
            description = "فعال‌کردن مجدد یک شعبه غیرفعال"
    )
    public ResponseEntity<BusinessBranchResponse> activate(
            @PathVariable Long businessId,
            @PathVariable Long branchId,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        BusinessBranchEntity branch = branchService.activate(
                businessId,
                branchId,
                userId
        );

        return ResponseEntity.ok(branchMapper.toResponse(branch));
    }

    private Long getUserId(Authentication authentication) {
        if (authentication == null ||
                !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            throw new AccessDeniedException("دسترسی غیرمجاز");
        }

        try {
            return Long.valueOf(userDetails.getUsername());
        } catch (NumberFormatException exception) {
            throw new AccessDeniedException("شناسه کاربر معتبر نیست");
        }
    }

    private CityEntity createCityReference(Long cityId) {
        if (cityId == null) {
            return null;
        }

        CityEntity city = new CityEntity();
        city.setId(cityId);
        return city;
    }
}

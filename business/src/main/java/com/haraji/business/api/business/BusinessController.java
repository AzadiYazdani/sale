package com.haraji.business.api.business;

import com.haraji.baseinfo.database.entity.business.ActivityTypeEntity;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.mapper.business.BusinessMapper;
import com.haraji.business.service.business.BusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/businesses")
@RequiredArgsConstructor
@Tag(name = "Businesses", description = "مدیریت کسب‌وکارها")
@SecurityRequirement(name = "bearerAuth")
public class BusinessController {

    private final BusinessService businessService;
    private final BusinessMapper businessMapper;

    @PostMapping
    @Operation(
            summary = "ثبت کسب‌وکار",
            description = "ثبت کسب‌وکار جدید به همراه شعب و لینک‌های ارتباطی توسط مالک"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "کسب‌وکار با موفقیت ثبت شد",
                    content = @Content(schema = @Schema(implementation = BusinessResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "اطلاعات ورودی نامعتبر است"),
            @ApiResponse(responseCode = "401", description = "کاربر احراز هویت نشده است")
    })
    public ResponseEntity<BusinessResponse> register(
            @Valid @RequestBody BusinessCreateRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId) {

        BusinessEntity savedBusiness = businessService.register(request, userId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(businessMapper.toResponse(savedBusiness));
    }

    @PutMapping("/{businessId}")
    @Operation(
            summary = "ویرایش کسب‌وکار",
            description = "ویرایش اطلاعات کسب‌وکار متعلق به کاربر"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "اطلاعات با موفقیت ویرایش شد"),
            @ApiResponse(responseCode = "400", description = "اطلاعات ورودی نامعتبر است"),
            @ApiResponse(responseCode = "401", description = "کاربر احراز هویت نشده است"),
            @ApiResponse(responseCode = "404", description = "کسب‌وکار یافت نشد یا متعلق به کاربر نیست")
    })
    public ResponseEntity<BusinessResponse> update(
            @Parameter(description = "شناسه کسب‌وکار", example = "10")
            @PathVariable Long businessId,
            @Valid @RequestBody BusinessUpdateRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId) {

        BusinessEntity updatedBusiness = new BusinessEntity();
        updatedBusiness.setName(request.name());
        updatedBusiness.setDescription(request.description());
        updatedBusiness.setBusinessType(request.businessType());
        updatedBusiness.setActivityType(
                createActivityTypeReference(request.activityTypeId())
        );

        BusinessEntity business = businessService.update(
                businessId,
                userId,
                updatedBusiness
        );

        return ResponseEntity.ok(businessMapper.toResponse(business));
    }

    @GetMapping("/my")
    @Operation(
            summary = "فهرست کسب‌وکارهای من",
            description = "دریافت فهرست کسب‌وکارهایی که کاربر مالک فعال آن‌هاست"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "فهرست کسب‌وکارها"),
            @ApiResponse(responseCode = "401", description = "کاربر احراز هویت نشده است")
    })
    public ResponseEntity<Page<BusinessSummaryResponse>> getMyBusinesses(
            @PageableDefault(size = 20, sort = "createdDate") Pageable pageable,
            @AuthenticationPrincipal(expression = "id") Long userId) {

        Page<BusinessSummaryResponse> result =
                businessService.getMyBusinesses(userId, pageable)
                        .map(businessMapper::toSummaryResponse);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{businessId}")
    @Operation(
            summary = "مشاهده اطلاعات کسب‌وکار",
            description = "دریافت اطلاعات کسب‌وکار متعلق به کاربر جاری"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "اطلاعات کسب‌وکار",
                    content = @Content(schema = @Schema(implementation = BusinessResponse.class))
            ),
            @ApiResponse(responseCode = "401", description = "کاربر احراز هویت نشده است"),
            @ApiResponse(responseCode = "404", description = "کسب‌وکار یافت نشد یا متعلق به کاربر نیست")
    })
    public ResponseEntity<BusinessResponse> getById(
            @Parameter(description = "شناسه کسب‌وکار", example = "10")
            @PathVariable Long businessId,
            @AuthenticationPrincipal(expression = "id") Long userId) {

        BusinessEntity business =
                businessService.getByIdAndOwner(businessId, userId);

        return ResponseEntity.ok(businessMapper.toResponse(business));
    }

    @PostMapping("/{businessId}/submit-for-review")
    @Operation(
            summary = "ارسال کسب‌وکار برای بررسی",
            description = "ارسال اطلاعات کسب‌وکار به مدیر سامانه برای بررسی و اعتبارسنجی"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "کسب‌وکار برای بررسی ارسال شد"),
            @ApiResponse(responseCode = "400", description = "شرایط لازم برای ارسال فراهم نیست"),
            @ApiResponse(responseCode = "401", description = "کاربر احراز هویت نشده است"),
            @ApiResponse(responseCode = "404", description = "کسب‌وکار یافت نشد یا متعلق به کاربر نیست")
    })
    public ResponseEntity<BusinessResponse> submitForReview(
            @Parameter(description = "شناسه کسب‌وکار", example = "10")
            @PathVariable Long businessId,
            @AuthenticationPrincipal(expression = "id") Long userId) {

        BusinessEntity business =
                businessService.submitForReview(businessId, userId);

        return ResponseEntity.ok(businessMapper.toResponse(business));
    }

    private ActivityTypeEntity createActivityTypeReference(Long activityTypeId) {
        if (activityTypeId == null) {
            return null;
        }

        ActivityTypeEntity activityType = new ActivityTypeEntity();
        activityType.setId(activityTypeId);
        return activityType;
    }
}


package com.haraji.business.api.business;

import com.haraji.common.dto.ApiResponse;
import com.haraji.business.mapper.business.BusinessMapper;
import com.haraji.business.service.business.BusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/businesses/admin")
@Tag(name = "Business administration", description = "مدیریت و بررسی کسب‌وکارها")
@Validated
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class BusinessAdminController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id");
    private static final int MAX_PAGE_SIZE = 100;

    private final BusinessService businessService;
    private final BusinessMapper businessMapper;

    @GetMapping("/pending-review")
    @Operation(summary = "دریافت کسب‌وکارهای در انتظار بررسی")
    public ResponseEntity<ApiResponse<Page<BusinessResponse>>> getPendingReview(
            @ParameterObject
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC)
            Pageable pageable) {

        validatePageable(pageable);

        Page<BusinessResponse> response = businessService
                .getPendingReview(pageable)
                .map(businessMapper::toResponse);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{businessId}/verify")
    @Operation(summary = "تأیید کسب‌وکار")
    public ResponseEntity<ApiResponse<BusinessResponse>> verify(
            @PathVariable @Min(1) Long businessId,
            @AuthenticationPrincipal(expression = "id") Long userId) {

        BusinessResponse response = businessMapper.toResponse(
                businessService.verify(businessId, userId)
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{businessId}/reject")
    @Operation(summary = "رد کسب‌وکار")
    public ResponseEntity<ApiResponse<BusinessResponse>> reject(
            @PathVariable @Min(1) Long businessId,
            @RequestBody @Valid BusinessRejectRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId) {

        BusinessResponse response = businessMapper.toResponse(
                businessService.reject(businessId, userId, request.rejectionReason())
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    private void validatePageable(Pageable pageable) {
        if (pageable.getPageNumber() < 0) {
            throw new IllegalArgumentException("شماره صفحه نمی‌تواند منفی باشد.");
        }

        if (pageable.getPageSize() < 1 || pageable.getPageSize() > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("تعداد اقلام در هر صفحه باید بین ۱ تا ۱۰۰ باشد.");
        }

        for (Sort.Order order : pageable.getSort()) {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new IllegalArgumentException(
                        "فیلد مرتب‌سازی نامعتبر است. مقادیر مجاز: " +
                                String.join(", ", ALLOWED_SORT_FIELDS)
                );
            }
        }
    }
}


package com.haraji.baseinfo.api.businessCategory;

import com.haraji.baseinfo.service.business.businesscategory.BusinessCategoryService;
import com.haraji.common.dto.ApiResponse;
import com.haraji.common.logging.LogLevel;
import com.haraji.common.logging.MethodLogging;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/businesscategory")
@Validated
@RequiredArgsConstructor
@MethodLogging(level = LogLevel.INFO)
@Tag(name = "Business Category", description = "مدیریت رسته‌های واحد صنفی")
public class BusinessCategoryController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("title");
    private static final int MAX_PAGE_SIZE = 100;

    private final BusinessCategoryService businessCategoryService;

    @GetMapping
    @Operation(summary = "دریافت تمام رسته‌های واحد صنفی")
    public ResponseEntity<ApiResponse<List<BusinessCategoryResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(businessCategoryService.getAll()));
    }


    @GetMapping("/paging")
    @Operation(summary = "دریافت رسته‌های واحد صنفی به صورت صفحه‌بندی‌شده")
    public ResponseEntity<ApiResponse<Page<BusinessCategoryResponse>>> getAllByPaging(
            @RequestParam(defaultValue = "0") @Min(0)
            @Parameter(description = "شماره صفحه", example = "0") int pageNo,

            @RequestParam(defaultValue = "20") @Min(1)
            @Parameter(description = "تعداد اقلام در هر صفحه", example = "20") int pageSize,

            @RequestParam(required = false)
            @Parameter(description = "نام فیلد مرتب‌سازی", example = "title") String sortName,

            @RequestParam(required = false)
            @Parameter(description = "جهت مرتب‌سازی (ASC یا DESC)", example = "ASC") String direction) {

        if (pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("تعداد اقلام در هر صفحه نمی‌تواند بیشتر از ۱۰۰ باشد.");
        }

        String sortColumn = sortName == null || sortName.isBlank() ? "title" : sortName.trim();

        if (!ALLOWED_SORT_FIELDS.contains(sortColumn)) {
            throw new IllegalArgumentException("فیلد مرتب‌سازی نامعتبر است. مقادیر مجاز: title");
        }

        String sortDirection = direction == null || direction.isBlank() ? "ASC" : direction.trim();

        if (!"ASC".equalsIgnoreCase(sortDirection) && !"DESC".equalsIgnoreCase(sortDirection)) {
            throw new IllegalArgumentException("جهت مرتب‌سازی نامعتبر است. مقادیر مجاز: ASC, DESC");
        }

        Sort.Direction sortOrder = Sort.Direction.valueOf(sortDirection.toUpperCase());
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(sortOrder, sortColumn));

        return ResponseEntity.ok(
                ApiResponse.success(businessCategoryService.getAllByPaging(pageable))
        );
    }


    @GetMapping("/{id}")
    @Operation(summary = "دریافت رسته واحد صنفی بر اساس شناسه")
    public ResponseEntity<ApiResponse<BusinessCategoryResponse>> getById(
            @PathVariable @Min(1) Long id) {

        return ResponseEntity.ok(ApiResponse.success(businessCategoryService.getById(id)));
    }

    @GetMapping("/union/{businessUnionId}")
    @Operation(summary = "دریافت رسته‌های یک اتحادیه")
    public ResponseEntity<ApiResponse<List<BusinessCategoryResponse>>> getByBusinessUnionId(
            @PathVariable @Min(1) Long businessUnionId) {

        return ResponseEntity.ok(
                ApiResponse.success(businessCategoryService.getAllByBusinessUnionId(businessUnionId))
        );
    }

    @GetMapping("/search")
    @Operation(summary = "جست‌وجوی رسته بر اساس عنوان")
    public ResponseEntity<ApiResponse<List<BusinessCategoryResponse>>> search(
            @RequestParam("title") @NotBlank String title) {

        return ResponseEntity.ok(ApiResponse.success(businessCategoryService.searchTitle(title)));
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "ثبت رسته جدید")
    public ResponseEntity<ApiResponse<BusinessCategoryResponse>> create(
            @Valid @RequestBody BusinessCategoryRequest request) {

        return ResponseEntity.ok(ApiResponse.success(businessCategoryService.create(request)));
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "ویرایش رسته")
    public ResponseEntity<ApiResponse<BusinessCategoryResponse>> update(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody BusinessCategoryRequest request) {

        return ResponseEntity.ok(ApiResponse.success(businessCategoryService.update(id, request)));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "حذف رسته")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable @Min(1) Long id) {

        businessCategoryService.delete(id);

        return ResponseEntity.ok(ApiResponse.success(null));
    }

    private void validatePageable(Pageable pageable) {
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


package com.haraji.baseinfo.api.businessUnion;

import com.haraji.baseinfo.service.business.businessunion.BusinessUnionService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/businessunion")
@Validated
@RequiredArgsConstructor
@MethodLogging(level = LogLevel.INFO)
@Tag(name = "Business Union", description = "مدیریت اتحادیه‌های صنفی")
public class BusinessUnionController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("title");
    private static final int MAX_PAGE_SIZE = 100;

    private final BusinessUnionService businessUnionService;

    @GetMapping
    @Operation(summary = "دریافت تمام اتحادیه‌های صنفی")
    public ResponseEntity<ApiResponse<List<BusinessUnionResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(businessUnionService.getAll()));
    }

    @GetMapping("/paging")
    @Operation(summary = "دریافت صفحه‌بندی‌شده اتحادیه‌ها با امکان فیلتر استان، شهر و عنوان")
    public ResponseEntity<ApiResponse<Page<BusinessUnionResponse>>> getAllByPaging(
            @RequestParam(required = false) @Min(1) Long provinceId,
            @RequestParam(required = false) @Min(1) Long cityId,
            @RequestParam(required = false) String title,

            @RequestParam(defaultValue = "0") @Min(0)
            @Parameter(description = "شماره صفحه", example = "0") int pageNo,

            @RequestParam(defaultValue = "20") @Min(1)
            @Parameter(description = "تعداد اقلام در هر صفحه", example = "20") int pageSize,

            @RequestParam(required = false)
            @Parameter(description = "نام فیلد مرتب‌سازی", example = "title") String sortName,

            @RequestParam(required = false)
            @Parameter(description = "جهت مرتب‌سازی (ASC یا DESC)", example = "DESC") String direction) {

        Pageable pageable = createPageable(pageNo, pageSize, sortName, direction);

        return ResponseEntity.ok(ApiResponse.success(
                businessUnionService.getAllByFilters(provinceId, cityId, title, pageable)
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "دریافت اتحادیه صنفی بر اساس شناسه")
    public ResponseEntity<ApiResponse<BusinessUnionResponse>> getById(
            @PathVariable @Min(1) Long id) {

        return ResponseEntity.ok(ApiResponse.success(businessUnionService.getById(id)));
    }

    @GetMapping("/city/{cityId}")
    @Operation(summary = "دریافت تمام اتحادیه‌های صنفی یک شهر برای کمبو")
    public ResponseEntity<ApiResponse<List<BusinessUnionResponse>>> getAllByCityId(
            @PathVariable @Min(1) Long cityId) {

        return ResponseEntity.ok(ApiResponse.success(
                businessUnionService.getAllByCityId(cityId)
        ));
    }

    @GetMapping("/city/{cityId}/paging")
    @Operation(summary = "دریافت صفحه‌بندی‌شده اتحادیه‌های صنفی یک شهر")
    public ResponseEntity<ApiResponse<Page<BusinessUnionResponse>>> getAllByCityIdPaging(
            @PathVariable @Min(1) Long cityId,

            @RequestParam(defaultValue = "0") @Min(0)
            @Parameter(description = "شماره صفحه", example = "0") int pageNo,

            @RequestParam(defaultValue = "20") @Min(1)
            @Parameter(description = "تعداد اقلام در هر صفحه", example = "20") int pageSize,

            @RequestParam(required = false)
            @Parameter(description = "نام فیلد مرتب‌سازی", example = "title") String sortName,

            @RequestParam(required = false)
            @Parameter(description = "جهت مرتب‌سازی (ASC یا DESC)", example = "DESC") String direction) {

        Pageable pageable = createPageable(pageNo, pageSize, sortName, direction);

        return ResponseEntity.ok(ApiResponse.success(
                businessUnionService.getAllByCityIdPaging(cityId, pageable)
        ));
    }

    @GetMapping("/search")
    @Operation(summary = "جست‌وجوی اتحادیه صنفی بر اساس عنوان")
    public ResponseEntity<ApiResponse<List<BusinessUnionResponse>>> search(
            @RequestParam("title") @NotBlank String title) {

        return ResponseEntity.ok(ApiResponse.success(
                businessUnionService.searchTitle(title)
        ));
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "ثبت اتحادیه صنفی")
    public ResponseEntity<ApiResponse<BusinessUnionResponse>> create(
            @Valid @RequestBody BusinessUnionRequest request) {

        return ResponseEntity.ok(ApiResponse.success(
                businessUnionService.create(request)
        ));
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "ویرایش اتحادیه صنفی")
    public ResponseEntity<ApiResponse<BusinessUnionResponse>> update(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody BusinessUnionRequest request) {

        return ResponseEntity.ok(ApiResponse.success(
                businessUnionService.update(id, request)
        ));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "حذف اتحادیه صنفی")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable @Min(1) Long id) {

        businessUnionService.delete(id);

        return ResponseEntity.ok(ApiResponse.success(null));
    }

    private Pageable createPageable(int pageNo, int pageSize, String sortName, String direction) {
        if (pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("تعداد اقلام در هر صفحه نمی‌تواند بیشتر از ۱۰۰ باشد.");
        }

        String sortColumn = sortName == null || sortName.isBlank() ? "title" : sortName.trim();

        if (!ALLOWED_SORT_FIELDS.contains(sortColumn)) {
            throw new IllegalArgumentException("فیلد مرتب‌سازی نامعتبر است. مقادیر مجاز: title");
        }

        String sortDirection = direction == null || direction.isBlank() ? "DESC" : direction.trim();

        if (!"ASC".equalsIgnoreCase(sortDirection) && !"DESC".equalsIgnoreCase(sortDirection)) {
            throw new IllegalArgumentException("جهت مرتب‌سازی نامعتبر است. مقادیر مجاز: ASC, DESC");
        }

        Sort.Direction sortOrder = Sort.Direction.valueOf(sortDirection.toUpperCase());

        return PageRequest.of(pageNo, pageSize, Sort.by(sortOrder, sortColumn));
    }
}

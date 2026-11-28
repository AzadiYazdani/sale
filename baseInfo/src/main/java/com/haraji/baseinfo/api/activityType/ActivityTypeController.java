
package com.haraji.baseinfo.api.activityType;

import com.haraji.baseinfo.service.business.activitytype.ActivityTypeService;
import com.haraji.common.dto.ApiResponse;
import com.haraji.common.logging.LogLevel;
import com.haraji.common.logging.MethodLogging;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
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
@RequestMapping("/activitytype")
@Validated
@RequiredArgsConstructor
@MethodLogging(level = LogLevel.INFO)
@Tag(name = "Activity Type", description = "مدیریت انواع فعالیت")
public class ActivityTypeController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("title");

    private final ActivityTypeService activityTypeService;

    @GetMapping
    @Operation(summary = "دریافت تمام انواع فعالیت")
    public ResponseEntity<ApiResponse<List<ActivityTypeResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(activityTypeService.getAll()));
    }

    @GetMapping("/paging")
    @Operation(summary = "دریافت انواع فعالیت به صورت صفحه‌بندی‌شده")
    public ResponseEntity<ApiResponse<Page<ActivityTypeResponse>>> getAllByPaging(
            @RequestParam(defaultValue = "0") @Min(0) Integer page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) Integer size,
            @RequestParam(required = false) List<String> sort) {

        Pageable pageable = createPageable(page, size, sort);

        return ResponseEntity.ok(ApiResponse.success(activityTypeService.getAllByPaging(pageable)));
    }

    private Pageable createPageable(Integer page, Integer size, List<String> sort) {
        if (sort == null || sort.isEmpty()) {
            return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "title"));
        }

        Sort.Order order = null;

        for (String sortParameter : sort) {
            if (sortParameter == null || sortParameter.isBlank()) {
                throw new IllegalArgumentException("پارامتر مرتب‌سازی نامعتبر است.");
            }

            String[] parts = sortParameter.split(",", -1);

            if (parts.length > 2) {
                throw new IllegalArgumentException("فرمت پارامتر مرتب‌سازی نامعتبر است.");
            }

            String property = parts[0].trim();

            if (!ALLOWED_SORT_FIELDS.contains(property)) {
                throw new IllegalArgumentException("فیلد مرتب‌سازی مجاز نیست.");
            }

            Sort.Direction direction = Sort.Direction.DESC;

            if (parts.length == 2) {
                try {
                    direction = Sort.Direction.fromString(parts[1].trim());
                } catch (IllegalArgumentException exception) {
                    throw new IllegalArgumentException("جهت مرتب‌سازی باید ASC یا DESC باشد.");
                }
            }

            if (order != null) {
                throw new IllegalArgumentException("فقط یک فیلد برای مرتب‌سازی مجاز است.");
            }

            order = new Sort.Order(direction, property);
        }

        return PageRequest.of(page, size, Sort.by(order));
    }

    @GetMapping("/{id}")
    @Operation(summary = "دریافت نوع فعالیت بر اساس شناسه")
    public ResponseEntity<ApiResponse<ActivityTypeResponse>> getById(
            @PathVariable @Min(1) Long id) {
        return ResponseEntity.ok(ApiResponse.success(activityTypeService.getById(id)));
    }

    @GetMapping("/search")
    @Operation(summary = "جست‌وجوی انواع فعالیت بر اساس عنوان")
    public ResponseEntity<ApiResponse<List<ActivityTypeResponse>>> search(
            @RequestParam("title") @NotBlank String title) {
        return ResponseEntity.ok(ApiResponse.success(activityTypeService.searchTitle(title)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "افزودن نوع فعالیت")
    public ResponseEntity<ApiResponse<ActivityTypeResponse>> create(
            @Valid @RequestBody ActivityTypeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(activityTypeService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "ویرایش نوع فعالیت")
    public ResponseEntity<ApiResponse<ActivityTypeResponse>> update(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody ActivityTypeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(activityTypeService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "حذف نوع فعالیت")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable @Min(1) Long id) {
        activityTypeService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}


package com.haraji.baseinfo.api.location;

import com.haraji.baseinfo.service.location.province.ProvinceService;
import com.haraji.common.dto.ApiResponse;
import com.haraji.common.logging.LogLevel;
import com.haraji.common.logging.MethodLogging;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/location/provinces")
@Validated
@RequiredArgsConstructor
@MethodLogging(level = LogLevel.INFO)
@Tag(name = "Province", description = "مدیریت استان‌ها")
public class ProvinceController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name");

    private final ProvinceService provinceService;

    @GetMapping(value = "/all", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "دریافت همه استان‌ها")
    public ResponseEntity<ApiResponse<List<ProvinceResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(provinceService.getAll()));
    }

    @GetMapping(value = "/paging", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "دریافت استان‌ها به صورت صفحه‌بندی‌شده")
    public ResponseEntity<ApiResponse<Page<ProvinceResponse>>> getAllByPaging(
            @RequestParam(defaultValue = "0") @Min(0)
            @Parameter(description = "شماره صفحه", example = "0") int pageNo,

            @RequestParam(defaultValue = "20") @Min(1)
            @Parameter(description = "تعداد اقلام در هر صفحه", example = "20") int pageSize,

            @RequestParam(required = false)
            @Parameter(description = "نام فیلد مرتب‌سازی", example = "name") String sortName,

            @RequestParam(required = false)
            @Parameter(description = "جهت مرتب‌سازی (ASC یا DESC)", example = "DESC") String direction) {

        if (pageSize > 100) {
            throw new IllegalArgumentException("تعداد اقلام در هر صفحه نمی‌تواند بیشتر از ۱۰۰ باشد.");
        }

        String sortColumn = sortName == null || sortName.isBlank() ? "name" : sortName.trim();

        if (!ALLOWED_SORT_FIELDS.contains(sortColumn)) {
            throw new IllegalArgumentException("فیلد مرتب‌سازی نامعتبر است. مقادیر مجاز: id, name");
        }

        String sortDirection = direction == null || direction.isBlank() ? "DESC" : direction.trim();

        if (!"ASC".equalsIgnoreCase(sortDirection) && !"DESC".equalsIgnoreCase(sortDirection)) {
            throw new IllegalArgumentException("جهت مرتب‌سازی نامعتبر است. مقادیر مجاز: ASC, DESC");
        }

        Sort.Direction sortOrder = Sort.Direction.valueOf(sortDirection.toUpperCase());
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(sortOrder, sortColumn));

        return ResponseEntity.ok(ApiResponse.success(provinceService.getAllByPaging(pageable)));
    }

    @GetMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "جست‌وجوی استان بر اساس نام")
    public ResponseEntity<ApiResponse<List<ProvinceResponse>>> search(
            @RequestParam("name") @NotBlank
            @Parameter(description = "بخشی از نام استان", example = "آذر") String name) {
        return ResponseEntity.ok(ApiResponse.success(provinceService.searchTitle(name)));
    }

    @GetMapping(value = "/{provinceId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "دریافت استان بر اساس شناسه")
    public ResponseEntity<ApiResponse<ProvinceResponse>> getById(
            @PathVariable @Min(1)
            @Parameter(description = "شناسه استان", example = "1") Long provinceId) {
        return ResponseEntity.ok(ApiResponse.success(provinceService.getById(provinceId)));
    }
}

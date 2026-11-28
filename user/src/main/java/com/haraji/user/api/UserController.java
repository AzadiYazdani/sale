package com.haraji.user.api;

import com.haraji.common.dto.ApiResponse;
import com.haraji.common.logging.LogLevel;
import com.haraji.common.logging.MethodLogging;
import com.haraji.user.dto.AdminUserResponse;
import com.haraji.user.dto.UserAccessUpdateRequest;
import com.haraji.user.dto.UserEditRequest;
import com.haraji.user.dto.UserResponse;
import com.haraji.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/users", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "User operations", description = "عملیات مربوط به کاربران")
@Validated
@MethodLogging(level = LogLevel.DEBUG, logResult = false)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "یافتن همه کاربران به صورت صفحه‌بندی‌شده")
    public ResponseEntity<ApiResponse<Page<AdminUserResponse>>> getAllUsers(
            @ParameterObject
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC)
            Pageable pageable) {

        Page<AdminUserResponse> response = userService.getAllByPaging(pageable);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "یافتن کاربر با شناسه")
    public ResponseEntity<ApiResponse<AdminUserResponse>> getById(
            @PathVariable("userId")
            @Min(1)
            @Parameter(description = "شناسه کاربر", example = "1", required = true)
            Long userId) {

        AdminUserResponse response = userService.getById(userId);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "جستجوی کاربران")
    public ResponseEntity<ApiResponse<Page<AdminUserResponse>>> searchUsers(
            @RequestParam String keyword,
            @ParameterObject Pageable pageable) {

        Page<AdminUserResponse> response = userService.searchUsers(keyword, pageable);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "دریافت پروفایل کاربر جاری")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal(expression = "id") Long userId) {

        UserResponse response = userService.getCurrentUser(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "تکمیل یا ویرایش پروفایل کاربر جاری")
    public ResponseEntity<ApiResponse<UserResponse>> editUser(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @RequestBody @Valid UserEditRequest request) {

        UserResponse response = userService.editUser(userId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "ویرایش پروفایل کاربر توسط مدیر")
    public ResponseEntity<ApiResponse<AdminUserResponse>> editByAdmin(
            @PathVariable("userId")
            @Min(1)
            @Parameter(description = "شناسه کاربر", example = "1", required = true)
            Long userId,
            @RequestBody @Valid UserEditRequest request) {

        AdminUserResponse response = userService.editUserByAdmin(userId, request);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{userId}/access")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "تغییر نقش و وضعیت دسترسی کاربر توسط مدیر")
    public ResponseEntity<ApiResponse<AdminUserResponse>> updateUserAccess(
            @PathVariable("userId") @Min(1) Long userId,
            @AuthenticationPrincipal(expression = "id") Long adminUserId,
            @RequestBody @Valid UserAccessUpdateRequest request) {

        AdminUserResponse response =
                userService.updateUserAccess(userId, adminUserId, request);

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}

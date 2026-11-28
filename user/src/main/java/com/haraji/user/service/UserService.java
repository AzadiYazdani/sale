package com.haraji.user.service;

import com.haraji.user.dto.AdminUserResponse;
import com.haraji.user.dto.UserAccessUpdateRequest;
import com.haraji.user.dto.UserEditRequest;
import com.haraji.user.dto.UserResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;

@Validated
public interface UserService {

    Page<AdminUserResponse> getAllByPaging(Pageable pageable);

    AdminUserResponse getById(@Min(1) Long id);

    Page<AdminUserResponse> searchUsers(String keyword, Pageable pageable);

    UserResponse getCurrentUser(@Min(1) Long userId);

    UserResponse editUser(@Min(1) Long userId, @Valid UserEditRequest request);

    AdminUserResponse editUserByAdmin(@Min(1) Long userId, @Valid UserEditRequest request);

    AdminUserResponse updateUserAccess(
            @Min(1) Long userId,
            @Min(1) Long adminUserId,
            @Valid UserAccessUpdateRequest request
    );
}

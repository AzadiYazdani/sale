package com.haraji.user.service;

import com.haraji.common.util.DateUtil;
import com.haraji.user.constant.IdentifierType;
import com.haraji.user.constant.RoleType;
import com.haraji.user.database.entity.PersonEntity;
import com.haraji.user.database.entity.UserEntity;
import com.haraji.user.database.repository.PersonRepository;
import com.haraji.user.database.repository.UserRepository;
import com.haraji.user.dto.AdminUserResponse;
import com.haraji.user.dto.UserAccessUpdateRequest;
import com.haraji.user.dto.UserEditRequest;
import com.haraji.user.dto.UserResponse;
import com.haraji.user.mapper.UserMapper;
import com.haraji.user.exception.DuplicateIdentifierException;
import com.haraji.user.exception.DuplicateNationalCodeException;
import com.haraji.user.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final UserSessionRevocationService userSessionRevocationService;
    private final UserMapper userMapper;

    @Override
    public Page<AdminUserResponse> getAllByPaging(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(userMapper::toAdminUserResponse);
    }

    @Override
    public AdminUserResponse getById(Long id) {
        return userMapper.toAdminUserResponse(findUserById(id));
    }

    @Override
    public Page<AdminUserResponse> searchUsers(String keyword, Pageable pageable) {
        if (!StringUtils.hasText(keyword)) {
            throw new IllegalArgumentException("Search term is required.");
        }

        return userRepository.searchUsers(keyword.trim(), pageable)
                .map(userMapper::toAdminUserResponse);
    }

    @Override
    public UserResponse getCurrentUser(Long userId) {
        return userMapper.toUserResponse(findUserById(userId));
    }

    @Override
    @Transactional
    public UserResponse editUser(Long userId, UserEditRequest request) {
        return userMapper.toUserResponse(
                updateUser(findUserById(userId), request)
        );
    }

    @Override
    @Transactional
    public AdminUserResponse editUserByAdmin(Long userId, UserEditRequest request) {
        return userMapper.toAdminUserResponse(
                updateUser(findUserById(userId), request)
        );
    }

    @Override
    @Transactional
    public AdminUserResponse updateUserAccess(
            Long userId,
            Long adminUserId,
            UserAccessUpdateRequest request
    ) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("شناسه کاربر معتبر نیست.");
        }

        if (adminUserId == null || adminUserId <= 0) {
            throw new IllegalArgumentException("شناسه مدیر معتبر نیست.");
        }

        if (request == null || (request.getRole() == null
                && request.getEnabled() == null
                && request.getLocked() == null)) {
            throw new IllegalArgumentException(
                    "حداقل یکی از فیلدهای دسترسی باید مشخص شود."
            );
        }

        if (Objects.equals(adminUserId, userId)) {
            throw new IllegalStateException(
                    "امکان تغییر دسترسی حساب کاربری خودتان وجود ندارد."
            );
        }

        UserEntity targetUser = findUserById(userId);

        RoleType newRole = request.getRole() != null
                ? request.getRole()
                : targetUser.getRole();

        boolean newEnabled = request.getEnabled() != null
                ? request.getEnabled()
                : Boolean.TRUE.equals(targetUser.getEnabled());

        boolean newLocked = request.getLocked() != null
                ? request.getLocked()
                : Boolean.TRUE.equals(targetUser.getLocked());

        // حساب مسدود باید غیرفعال باشد.
        if (newLocked) {
            newEnabled = false;
        }

        boolean currentlyActiveAdmin = targetUser.getRole() == RoleType.ADMIN
                && Boolean.TRUE.equals(targetUser.getEnabled())
                && !Boolean.TRUE.equals(targetUser.getLocked());

        boolean willRemainActiveAdmin = newRole == RoleType.ADMIN
                && newEnabled
                && !newLocked;

        // جلوگیری از غیرفعال شدن یا تغییر نقش آخرین مدیر فعال
        if (currentlyActiveAdmin && !willRemainActiveAdmin
                && userRepository.countByRoleAndEnabledTrueAndLockedFalse(RoleType.ADMIN) <= 1) {
            throw new IllegalStateException(
                    "امکان غیرفعال‌کردن، قفل‌کردن یا تغییر نقش آخرین مدیر فعال وجود ندارد."
            );
        }

        boolean accessChanged =
                targetUser.getRole() != newRole
                        || Boolean.TRUE.equals(targetUser.getEnabled()) != newEnabled
                        || Boolean.TRUE.equals(targetUser.getLocked()) != newLocked;

        targetUser.setRole(newRole);
        targetUser.setEnabled(newEnabled);
        targetUser.setLocked(newLocked);

        UserEntity savedUser = userRepository.save(targetUser);

        if (accessChanged) {
            userSessionRevocationService.revokeAll(savedUser.getId());
        }

        return userMapper.toAdminUserResponse(savedUser);
    }

    private UserEntity findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);
    }

    private UserEntity updateUser(UserEntity user, UserEditRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("User edit request is required.");
        }

        PersonEntity person = user.getPerson();

        if (person == null) {
            person = PersonEntity.newInstance()
                    .setUser(user)
                    .build();

            user.setPerson(person);
        }

        validateUniqueFields(request, person);

        if (StringUtils.hasText(request.getEmail())) {
            person.setEmail(request.getEmail().trim());
        }

        if (StringUtils.hasText(request.getMobile())) {
            person.setMobile(request.getMobile().trim());
        }

        if (StringUtils.hasText(request.getAddress())) {
            person.setAddress(request.getAddress().trim());
        }

        if (StringUtils.hasText(request.getFirstName())) {
            person.setFirstName(request.getFirstName().trim());
        }

        if (StringUtils.hasText(request.getLastName())) {
            person.setLastName(request.getLastName().trim());
        }

        if (StringUtils.hasText(request.getFatherName())) {
            person.setFatherName(request.getFatherName().trim());
        }

        if (StringUtils.hasText(request.getNationalCode())) {
            person.setNationalCode(request.getNationalCode().trim());
        }

        if (StringUtils.hasText(request.getIdentityNumber())) {
            person.setIdentityNumber(request.getIdentityNumber().trim());
        }

        if (StringUtils.hasText(request.getBirthDate())) {
            person.setBirthDate(
                    DateUtil.getLocalDateFromString(request.getBirthDate().trim())
            );
        }

        if (StringUtils.hasText(request.getBirthCity())) {
            person.setBirthCity(request.getBirthCity().trim());
        }

        return userRepository.save(user);
    }

    private void validateUniqueFields(
            UserEditRequest request,
            PersonEntity currentPerson
    ) {
        Long currentPersonId = currentPerson.getId();

        if (StringUtils.hasText(request.getNationalCode())) {
            personRepository.findByNationalCode(request.getNationalCode().trim())
                    .filter(person -> !Objects.equals(person.getId(), currentPersonId))
                    .ifPresent(person -> {
                        throw new DuplicateNationalCodeException();
                    });
        }

        if (StringUtils.hasText(request.getEmail())) {
            personRepository.findByEmail(request.getEmail().trim())
                    .filter(person -> !Objects.equals(person.getId(), currentPersonId))
                    .ifPresent(person -> {
                        throw new DuplicateIdentifierException(IdentifierType.EMAIL);
                    });
        }

        if (StringUtils.hasText(request.getMobile())) {
            personRepository.findByMobile(request.getMobile().trim())
                    .filter(person -> !Objects.equals(person.getId(), currentPersonId))
                    .ifPresent(person -> {
                        throw new DuplicateIdentifierException(IdentifierType.PHONE);
                    });
        }
    }
}

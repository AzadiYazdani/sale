package com.haraji.security.service.token;

import com.haraji.user.service.UserSessionRevocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserSessionRevocationServiceImpl
        implements UserSessionRevocationService {

    private final RefreshTokenService refreshTokenService;

    @Override
    public void revokeAll(Long userId) {
        refreshTokenService.revokeAll(userId);
    }
}


package com.haraji.security.service.token;

import com.haraji.user.constant.IdentifierType;
import com.haraji.security.database.entity.RefreshTokenEntity;
import com.haraji.user.database.entity.UserEntity;

public interface RefreshTokenService {

    String createRefreshToken(
            UserEntity user,
            String loginIdentifier,
            IdentifierType identifierType
    );

    RefreshTokenEntity validateRefreshToken(String token);

    void revoke(String token);

    void revokeAll(Long userId);
}

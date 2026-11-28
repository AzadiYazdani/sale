
package com.haraji.app.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.haraji.user.constant.IdentifierType;
import com.haraji.user.constant.RoleType;
import com.haraji.security.database.entity.RefreshTokenEntity;
import com.haraji.user.database.entity.UserEntity;
import com.haraji.security.database.repository.RefreshTokenRepository;
import com.haraji.user.database.repository.UserRepository;
import com.haraji.security.service.token.RefreshTokenService;
import com.haraji.security.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RefreshTokenIntegrationTest {

    private static final String TEST_USERNAME = "refresh-test-user";
    private static final IdentifierType TEST_IDENTIFIER_TYPE =
            IdentifierType.USERNAME;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void shouldRotateRefreshTokenAndLogoutSuccessfully() throws Exception {

        UserEntity user = createTestUser();

        String initialRefreshToken = createRefreshToken(user);

        String firstResponse = mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", initialRefreshToken)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode firstResult = objectMapper.readTree(firstResponse);
        String firstRefreshToken = firstResult.get("refreshToken").asText();

        assertNotEquals(initialRefreshToken, firstRefreshToken);
        assertTrue(getRefreshToken(initialRefreshToken).getRevoked());
        assertFalse(getRefreshToken(firstRefreshToken).getRevoked());

        String secondResponse = mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", firstRefreshToken)
                        )))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode secondResult = objectMapper.readTree(secondResponse);
        String secondRefreshToken = secondResult.get("refreshToken").asText();

        assertNotEquals(firstRefreshToken, secondRefreshToken);
        assertTrue(getRefreshToken(firstRefreshToken).getRevoked());
        assertFalse(getRefreshToken(secondRefreshToken).getRevoked());

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", secondRefreshToken)
                        )))
                .andExpect(status().isNoContent());

        assertTrue(getRefreshToken(secondRefreshToken).getRevoked());

        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", secondRefreshToken)
                        )))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void shouldPreserveLoginIdentifierAfterMultipleRefreshes() throws Exception {

        UserEntity user = createTestUser();

        String loginIdentifier = "test@example.com";
        IdentifierType identifierType = IdentifierType.EMAIL;

        String initialRefreshToken = refreshTokenService.createRefreshToken(
                user,
                loginIdentifier,
                identifierType
        );

        String firstResponse = refresh(initialRefreshToken);

        JsonNode firstResult = objectMapper.readTree(firstResponse);

        JwtUtil.TokenIdentity firstIdentity =
                jwtUtil.validateAndExtractIdentity(
                        firstResult.get("accessToken").asText()
                );

        assertEquals(user.getId(), firstIdentity.userId());
        assertEquals(loginIdentifier, firstIdentity.username());
        assertEquals(identifierType, firstIdentity.identifierType());

        String firstRefreshToken = firstResult.get("refreshToken").asText();

        RefreshTokenEntity firstRefreshEntity =
                getRefreshToken(firstRefreshToken);

        assertEquals(loginIdentifier, firstRefreshEntity.getLoginIdentifier());
        assertEquals(identifierType, firstRefreshEntity.getLoginIdentifierType());

        String secondResponse = refresh(firstRefreshToken);

        JsonNode secondResult = objectMapper.readTree(secondResponse);

        JwtUtil.TokenIdentity secondIdentity =
                jwtUtil.validateAndExtractIdentity(
                        secondResult.get("accessToken").asText()
                );

        assertEquals(user.getId(), secondIdentity.userId());
        assertEquals(loginIdentifier, secondIdentity.username());
        assertEquals(identifierType, secondIdentity.identifierType());

        String secondRefreshToken = secondResult.get("refreshToken").asText();

        RefreshTokenEntity secondRefreshEntity =
                getRefreshToken(secondRefreshToken);

        assertEquals(loginIdentifier, secondRefreshEntity.getLoginIdentifier());
        assertEquals(identifierType, secondRefreshEntity.getLoginIdentifierType());
    }

    @Test
    void shouldRejectInvalidRefreshToken() throws Exception {

        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", "invalid-refresh-token")
                        )))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void shouldAllowLogoutWithInvalidRefreshToken() throws Exception {

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", "invalid-refresh-token")
                        )))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectExpiredRefreshToken() throws Exception {

        UserEntity user = createTestUser();
        String expiredToken = createRefreshToken(user);

        RefreshTokenEntity refreshToken = getRefreshToken(expiredToken);
        refreshToken.setExpireAt(LocalDateTime.now().minusMinutes(1));

        refreshTokenRepository.saveAndFlush(refreshToken);

        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", expiredToken)
                        )))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void shouldKeepUsersRefreshTokensIndependent() throws Exception {

        UserEntity firstUser = createTestUser();
        UserEntity secondUser = createTestUser();

        String firstRefreshToken = createRefreshToken(firstUser);
        String secondRefreshToken = createRefreshToken(secondUser);

        String response = refresh(firstRefreshToken);

        JsonNode result = objectMapper.readTree(response);
        String newFirstRefreshToken = result.get("refreshToken").asText();

        assertTrue(getRefreshToken(firstRefreshToken).getRevoked());
        assertFalse(getRefreshToken(secondRefreshToken).getRevoked());

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", newFirstRefreshToken)
                        )))
                .andExpect(status().isNoContent());

        assertTrue(getRefreshToken(newFirstRefreshToken).getRevoked());
        assertFalse(getRefreshToken(secondRefreshToken).getRevoked());

        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", secondRefreshToken)
                        )))
                .andExpect(status().isOk());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldAllowOnlyOneConcurrentRefreshRequest() throws Exception {

        UserEntity user = createTestUser();
        String refreshToken = createRefreshToken(user);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Callable<Integer> refreshRequest = () -> {
                ready.countDown();
                start.await();

                return mockMvc.perform(post("/auth/token/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(
                                        Map.of("refreshToken", refreshToken)
                                )))
                        .andReturn()
                        .getResponse()
                        .getStatus();
            };

            Future<Integer> firstRequest = executor.submit(refreshRequest);
            Future<Integer> secondRequest = executor.submit(refreshRequest);

            assertTrue(ready.await(5, TimeUnit.SECONDS));

            start.countDown();

            int firstStatus = firstRequest.get(15, TimeUnit.SECONDS);
            int secondStatus = secondRequest.get(15, TimeUnit.SECONDS);

            int successCount =
                    (firstStatus == 200 ? 1 : 0) +
                            (secondStatus == 200 ? 1 : 0);

            int clientErrorCount =
                    (firstStatus >= 400 && firstStatus < 500 ? 1 : 0) +
                            (secondStatus >= 400 && secondStatus < 500 ? 1 : 0);

            assertEquals(1, successCount);
            assertEquals(1, clientErrorCount);

            assertTrue(getRefreshToken(refreshToken).getRevoked());

        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void shouldRevokeAllUserTokensWhenRevokedTokenIsReused() throws Exception {

        UserEntity firstUser = createTestUser();
        UserEntity secondUser = createTestUser();

        String initialToken = createRefreshToken(firstUser);
        String anotherSessionToken = createRefreshToken(firstUser);
        String secondUserToken = createRefreshToken(secondUser);

        String response = refresh(initialToken);

        JsonNode result = objectMapper.readTree(response);
        String newToken = result.get("refreshToken").asText();

        assertTrue(getRefreshToken(initialToken).getRevoked());
        assertFalse(getRefreshToken(newToken).getRevoked());
        assertFalse(getRefreshToken(anotherSessionToken).getRevoked());

        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", initialToken)
                        )))
                .andExpect(status().is4xxClientError());

        assertTrue(getRefreshToken(initialToken).getRevoked());
        assertTrue(getRefreshToken(newToken).getRevoked());
        assertTrue(getRefreshToken(anotherSessionToken).getRevoked());

        assertFalse(getRefreshToken(secondUserToken).getRevoked());
    }

    private String refresh(String refreshToken) throws Exception {

        return mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("refreshToken", refreshToken)
                        )))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private UserEntity createTestUser() {

        UserEntity user = new UserEntity();
        user.setPasswordHash("{noop}TestPassword123");
        user.setRole(RoleType.VIEWER);
        user.setEnabled(true);
        user.setLocked(false);

        return userRepository.saveAndFlush(user);
    }

    private String createRefreshToken(UserEntity user) {

        return refreshTokenService.createRefreshToken(
                user,
                TEST_USERNAME,
                TEST_IDENTIFIER_TYPE
        );
    }

    private RefreshTokenEntity getRefreshToken(String token) {

        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new AssertionError("Refresh token not found")
                );
    }
}

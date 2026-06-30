package com.studentmgmt.security;

import com.studentmgmt.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private static final String TEST_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private static final UUID TEST_USER_ID = UUID.randomUUID();
    private static final String TEST_EMAIL = "test@example.com";
    private static final Role TEST_ROLE = Role.STUDENT;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "accessTokenExpiration", 900000L);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshTokenExpiration", 604800000L);
        ReflectionTestUtils.setField(jwtTokenProvider, "issuer", "test-issuer");
    }

    @Test
    void generateAccessToken_shouldReturnValidToken() {
        String token = jwtTokenProvider.generateAccessToken(TEST_USER_ID, TEST_EMAIL, TEST_ROLE);
        assertThat(token).isNotNull().isNotEmpty();
    }

    @Test
    void validateToken_withValidToken_shouldReturnTrue() {
        String token = jwtTokenProvider.generateAccessToken(TEST_USER_ID, TEST_EMAIL, TEST_ROLE);
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
    }

    @Test
    void validateToken_withInvalidToken_shouldReturnFalse() {
        assertThat(jwtTokenProvider.validateToken("invalid.token.here")).isFalse();
    }

    @Test
    void extractEmail_shouldReturnCorrectEmail() {
        String token = jwtTokenProvider.generateAccessToken(TEST_USER_ID, TEST_EMAIL, TEST_ROLE);
        String extractedEmail = jwtTokenProvider.extractEmail(token);
        assertThat(extractedEmail).isEqualTo(TEST_EMAIL);
    }

    @Test
    void extractRole_shouldReturnCorrectRole() {
        String token = jwtTokenProvider.generateAccessToken(TEST_USER_ID, TEST_EMAIL, TEST_ROLE);
        Role extractedRole = jwtTokenProvider.extractRole(token);
        assertThat(extractedRole).isEqualTo(TEST_ROLE);
    }

    @Test
    void extractUserId_shouldReturnCorrectUserId() {
        String token = jwtTokenProvider.generateAccessToken(TEST_USER_ID, TEST_EMAIL, TEST_ROLE);
        UUID extractedUserId = jwtTokenProvider.extractUserId(token);
        assertThat(extractedUserId).isEqualTo(TEST_USER_ID);
    }

    @Test
    void generateRefreshToken_shouldContainRefreshType() {
        String token = jwtTokenProvider.generateRefreshToken(TEST_USER_ID, TEST_EMAIL);
        assertThat(jwtTokenProvider.extractTokenType(token)).isEqualTo("REFRESH");
    }

    @Test
    void generateAccessToken_shouldContainAccessType() {
        String token = jwtTokenProvider.generateAccessToken(TEST_USER_ID, TEST_EMAIL, TEST_ROLE);
        assertThat(jwtTokenProvider.extractTokenType(token)).isEqualTo("ACCESS");
    }
}

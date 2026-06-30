package com.studentmgmt.service;

import com.studentmgmt.config.ApplicationProperties;
import com.studentmgmt.dto.request.LoginRequest;
import com.studentmgmt.dto.request.RegisterRequest;
import com.studentmgmt.dto.response.AuthResponse;
import com.studentmgmt.entity.RefreshToken;
import com.studentmgmt.entity.User;
import com.studentmgmt.enums.Role;
import com.studentmgmt.exception.BusinessException;
import com.studentmgmt.exception.DuplicateResourceException;
import com.studentmgmt.repository.*;
import com.studentmgmt.security.JwtTokenProvider;
import com.studentmgmt.service.impl.AuthServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock private EmailVerificationTokenRepository emailVerificationTokenRepository;
    @Mock private LoginHistoryRepository loginHistoryRepository;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private RefreshTokenService refreshTokenService;
    @Mock private EmailService emailService;
    @Mock private ApplicationProperties applicationProperties;
    @Mock private HttpServletRequest httpServletRequest;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("encodedPassword")
                .role(Role.STUDENT)
                .enabled(true)
                .emailVerified(true)
                .build();

        registerRequest = new RegisterRequest(
                "John", "Doe", "john.doe@example.com",
                "+1234567890", "Password@1234", null, null, null, Role.STUDENT
        );

        ApplicationProperties.EmailVerification emailVerification = new ApplicationProperties.EmailVerification();
        emailVerification.setTokenExpiryHours(48);
        when(applicationProperties.getEmailVerification()).thenReturn(emailVerification);

        ApplicationProperties.AccountLock accountLock = new ApplicationProperties.AccountLock();
        accountLock.setMaxFailedAttempts(5);
        accountLock.setLockDurationMinutes(30);
        when(applicationProperties.getAccountLock()).thenReturn(accountLock);
    }

    @Test
    void register_withNewEmail_shouldSucceed() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(emailVerificationTokenRepository.save(any())).thenReturn(null);
        when(jwtTokenProvider.generateAccessToken(any(), anyString(), any())).thenReturn("accessToken");
        RefreshToken refreshToken = RefreshToken.builder().token("refreshToken").build();
        when(refreshTokenService.createRefreshToken(any(), any())).thenReturn(refreshToken);
        when(jwtTokenProvider.getAccessTokenExpiration()).thenReturn(900000L);
        when(httpServletRequest.getHeader(anyString())).thenReturn(null);
        when(httpServletRequest.getRemoteAddr()).thenReturn("127.0.0.1");

        AuthResponse response = authService.register(registerRequest, httpServletRequest);

        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isEqualTo("accessToken");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_withExistingEmail_shouldThrowDuplicateResourceException() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest, httpServletRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("User already exists with email");
    }

    @Test
    void login_withValidCredentials_shouldReturnTokens() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(authenticationManager.authenticate(any())).thenReturn(
                new UsernamePasswordAuthenticationToken("john.doe@example.com", "password"));
        when(userRepository.save(any())).thenReturn(testUser);
        when(loginHistoryRepository.save(any())).thenReturn(null);
        when(jwtTokenProvider.generateAccessToken(any(), anyString(), any())).thenReturn("accessToken");
        RefreshToken refreshToken = RefreshToken.builder().token("refreshToken").build();
        when(refreshTokenService.createRefreshToken(any(), any())).thenReturn(refreshToken);
        when(jwtTokenProvider.getAccessTokenExpiration()).thenReturn(900000L);
        when(httpServletRequest.getHeader(anyString())).thenReturn(null);
        when(httpServletRequest.getRemoteAddr()).thenReturn("127.0.0.1");

        LoginRequest loginRequest = new LoginRequest("john.doe@example.com", "password", false);
        AuthResponse response = authService.login(loginRequest, httpServletRequest);

        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isEqualTo("accessToken");
        assertThat(response.refreshToken()).isEqualTo("refreshToken");
    }

    @Test
    void login_withLockedAccount_shouldThrowBusinessException() {
        testUser.setAccountLockedUntil(LocalDateTime.now().plusMinutes(30));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        LoginRequest loginRequest = new LoginRequest("john.doe@example.com", "password", false);
        assertThatThrownBy(() -> authService.login(loginRequest, httpServletRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Account is locked");
    }

    @Test
    void login_withInvalidPassword_shouldThrowBusinessException() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));
        when(userRepository.save(any())).thenReturn(testUser);
        when(loginHistoryRepository.save(any())).thenReturn(null);
        when(httpServletRequest.getHeader(anyString())).thenReturn(null);
        when(httpServletRequest.getRemoteAddr()).thenReturn("127.0.0.1");

        LoginRequest loginRequest = new LoginRequest("john.doe@example.com", "wrongPassword", false);
        assertThatThrownBy(() -> authService.login(loginRequest, httpServletRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid email or password");
    }
}

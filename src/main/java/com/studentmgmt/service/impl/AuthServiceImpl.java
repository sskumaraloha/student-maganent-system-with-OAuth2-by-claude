package com.studentmgmt.service.impl;

import com.studentmgmt.config.ApplicationProperties;
import com.studentmgmt.constant.AppConstants;
import com.studentmgmt.dto.request.*;
import com.studentmgmt.dto.response.AuthResponse;
import com.studentmgmt.entity.*;
import com.studentmgmt.enums.AuthProvider;
import com.studentmgmt.enums.Role;
import com.studentmgmt.enums.UserStatus;
import com.studentmgmt.exception.BusinessException;
import com.studentmgmt.exception.DuplicateResourceException;
import com.studentmgmt.exception.EntityNotFoundException;
import com.studentmgmt.exception.TokenException;
import com.studentmgmt.repository.*;
import com.studentmgmt.security.JwtTokenProvider;
import com.studentmgmt.security.UserPrincipal;
import com.studentmgmt.service.AuthService;
import com.studentmgmt.service.EmailService;
import com.studentmgmt.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;
    private final ApplicationProperties applicationProperties;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request, HttpServletRequest servletRequest) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .password(passwordEncoder.encode(request.password()))
                .dateOfBirth(request.dateOfBirth())
                .gender(request.gender())
                .address(request.address())
                .role(request.role() != null ? request.role() : Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .enabled(false)
                .emailVerified(false)
                .authProvider(AuthProvider.LOCAL)
                .build();

        user = userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());

        sendEmailVerification(user);

        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user, servletRequest);

        return AuthResponse.of(
                accessToken, refreshToken.getToken(),
                jwtTokenProvider.getAccessTokenExpiration(),
                user.getId(), user.getEmail(), user.getFullName(), user.getRole()
        );
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest servletRequest) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> {
                    recordFailedLogin(null, servletRequest, "User not found");
                    return new EntityNotFoundException("Invalid email or password");
                });

        if (user.isAccountLocked()) {
            throw new BusinessException("Account is locked until " + user.getAccountLockedUntil(), HttpStatus.LOCKED);
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            user.setFailedLoginAttempts(0);
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);

            recordSuccessLogin(user, servletRequest);
            log.info("User logged in successfully: {}", user.getEmail());

            String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user, servletRequest);

            return AuthResponse.of(
                    accessToken, refreshToken.getToken(),
                    jwtTokenProvider.getAccessTokenExpiration(),
                    user.getId(), user.getEmail(), user.getFullName(), user.getRole()
            );
        } catch (BadCredentialsException e) {
            handleFailedLogin(user, servletRequest);
            throw new BusinessException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        } catch (LockedException e) {
            throw new BusinessException("Account is locked. Please try again later.", HttpStatus.LOCKED);
        }
    }

    @Override
    @Transactional
    public void logout(String token, HttpServletRequest request) {
        UserPrincipal currentUser = getCurrentUser();
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("User", currentUser.getId()));

        if (token != null) {
            refreshTokenService.revokeToken(token);
        }

        SecurityContextHolder.clearContext();
        log.info("User logged out: {}", user.getEmail());
    }

    @Override
    @Transactional
    public void logoutFromAllDevices(HttpServletRequest request) {
        UserPrincipal currentUser = getCurrentUser();
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("User", currentUser.getId()));

        refreshTokenService.revokeAllUserTokens(user);
        SecurityContextHolder.clearContext();
        log.info("User logged out from all devices: {}", user.getEmail());
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            passwordResetTokenRepository.invalidateAllUserTokens(user);
            String token = UUID.randomUUID().toString();
            int expiryHours = applicationProperties.getPasswordReset().getTokenExpiryHours();

            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .token(token)
                    .user(user)
                    .expiresAt(LocalDateTime.now().plusHours(expiryHours))
                    .build();
            passwordResetTokenRepository.save(resetToken);
            emailService.sendPasswordResetEmail(user, token);
            log.info("Password reset email sent to: {}", user.getEmail());
        });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BusinessException("Passwords do not match");
        }

        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new TokenException("Invalid or expired password reset token"));

        if (!resetToken.isValid()) {
            throw new TokenException("Password reset token has expired or been used");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        resetToken.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(resetToken);

        refreshTokenService.revokeAllUserTokens(user);
        log.info("Password reset successfully for user: {}", user.getEmail());
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request, HttpServletRequest servletRequest) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BusinessException("New passwords do not match");
        }

        UserPrincipal currentUser = getCurrentUser();
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("User", currentUser.getId()));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is incorrect", HttpStatus.BAD_REQUEST);
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        refreshTokenService.revokeAllUserTokens(user);
        log.info("Password changed for user: {}", user.getEmail());
    }

    @Override
    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationToken verificationToken = emailVerificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new TokenException("Invalid or expired email verification token"));

        if (!verificationToken.isValid()) {
            throw new TokenException("Email verification token has expired or been used");
        }

        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        user.setEnabled(true);
        userRepository.save(user);

        verificationToken.setVerified(true);
        verificationToken.setVerifiedAt(LocalDateTime.now());
        emailVerificationTokenRepository.save(verificationToken);

        log.info("Email verified for user: {}", user.getEmail());
    }

    @Override
    @Transactional
    public void resendVerificationEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found with email: " + email));

        if (user.isEmailVerified()) {
            throw new BusinessException("Email is already verified");
        }

        emailVerificationTokenRepository.invalidateAllUserTokens(user);
        sendEmailVerification(user);
        log.info("Verification email resent to: {}", user.getEmail());
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request, HttpServletRequest servletRequest) {
        RefreshToken oldToken = refreshTokenService.validateAndRotate(request.refreshToken());
        User user = oldToken.getUser();

        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user, servletRequest);

        return AuthResponse.of(
                newAccessToken, newRefreshToken.getToken(),
                jwtTokenProvider.getAccessTokenExpiration(),
                user.getId(), user.getEmail(), user.getFullName(), user.getRole()
        );
    }

    private void sendEmailVerification(User user) {
        emailVerificationTokenRepository.invalidateAllUserTokens(user);
        String token = UUID.randomUUID().toString();
        int expiryHours = applicationProperties.getEmailVerification().getTokenExpiryHours();

        EmailVerificationToken verificationToken = EmailVerificationToken.builder()
                .token(token)
                .user(user)
                .expiresAt(LocalDateTime.now().plusHours(expiryHours))
                .build();
        emailVerificationTokenRepository.save(verificationToken);
        emailService.sendVerificationEmail(user, token);
    }

    private void handleFailedLogin(User user, HttpServletRequest request) {
        int maxAttempts = applicationProperties.getAccountLock().getMaxFailedAttempts();
        int lockDuration = applicationProperties.getAccountLock().getLockDurationMinutes();

        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= maxAttempts) {
            user.setAccountLockedUntil(LocalDateTime.now().plusMinutes(lockDuration));
            log.warn("Account locked for user: {} due to {} failed attempts", user.getEmail(), attempts);
        }

        userRepository.save(user);
        recordFailedLogin(user, request, "Invalid credentials");
    }

    private void recordSuccessLogin(User user, HttpServletRequest request) {
        LoginHistory history = LoginHistory.builder()
                .user(user)
                .loginTime(LocalDateTime.now())
                .ipAddress(extractIpAddress(request))
                .userAgent(request.getHeader("User-Agent"))
                .success(true)
                .build();
        loginHistoryRepository.save(history);
    }

    private void recordFailedLogin(User user, HttpServletRequest request, String reason) {
        if (user != null) {
            LoginHistory history = LoginHistory.builder()
                    .user(user)
                    .loginTime(LocalDateTime.now())
                    .ipAddress(extractIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .success(false)
                    .failureReason(reason)
                    .build();
            loginHistoryRepository.save(history);
        }
    }

    private String extractIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (UserPrincipal) authentication.getPrincipal();
    }
}

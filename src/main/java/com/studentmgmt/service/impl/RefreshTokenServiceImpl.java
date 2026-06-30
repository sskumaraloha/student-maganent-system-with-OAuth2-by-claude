package com.studentmgmt.service.impl;

import com.studentmgmt.config.ApplicationProperties;
import com.studentmgmt.entity.RefreshToken;
import com.studentmgmt.entity.User;
import com.studentmgmt.exception.TokenException;
import com.studentmgmt.repository.RefreshTokenRepository;
import com.studentmgmt.security.JwtTokenProvider;
import com.studentmgmt.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final ApplicationProperties applicationProperties;

    @Override
    @Transactional
    public RefreshToken createRefreshToken(User user, HttpServletRequest request) {
        String tokenValue = jwtTokenProvider.generateRefreshToken(user.getId(), user.getEmail());
        long expiryMs = applicationProperties.getJwt().getRefreshTokenExpiration();

        RefreshToken refreshToken = RefreshToken.builder()
                .token(tokenValue)
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(expiryMs / 1000))
                .ipAddress(extractIpAddress(request))
                .deviceInfo(request.getHeader("User-Agent"))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    @Transactional
    public RefreshToken validateAndRotate(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new TokenException("Invalid refresh token"));

        if (!refreshToken.isValid()) {
            if (refreshToken.isRevoked()) {
                refreshTokenRepository.revokeAllUserTokens(refreshToken.getUser());
                throw new TokenException("Refresh token has been revoked. All sessions have been invalidated.");
            }
            throw new TokenException("Refresh token has expired. Please login again.");
        }

        refreshToken.setRevoked(true);
        refreshToken.setRevokedAt(LocalDateTime.now());
        refreshTokenRepository.save(refreshToken);

        log.debug("Refresh token rotated for user: {}", refreshToken.getUser().getEmail());
        return refreshToken;
    }

    @Override
    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepository.revokeToken(token);
    }

    @Override
    @Transactional
    public void revokeAllUserTokens(User user) {
        refreshTokenRepository.revokeAllUserTokens(user);
        log.info("All refresh tokens revoked for user: {}", user.getEmail());
    }

    private String extractIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

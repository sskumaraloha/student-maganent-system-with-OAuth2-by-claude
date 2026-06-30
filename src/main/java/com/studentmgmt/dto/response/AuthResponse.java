package com.studentmgmt.dto.response;

import com.studentmgmt.enums.Role;
import lombok.Builder;

import java.util.UUID;

@Builder
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        String email,
        String fullName,
        Role role
) {
    public static AuthResponse of(String accessToken, String refreshToken, long expiresIn,
                                   UUID userId, String email, String fullName, Role role) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .userId(userId)
                .email(email)
                .fullName(fullName)
                .role(role)
                .build();
    }
}

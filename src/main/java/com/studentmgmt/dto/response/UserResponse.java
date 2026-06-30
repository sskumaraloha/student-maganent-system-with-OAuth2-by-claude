package com.studentmgmt.dto.response;

import com.studentmgmt.enums.AuthProvider;
import com.studentmgmt.enums.Gender;
import com.studentmgmt.enums.Role;
import com.studentmgmt.enums.UserStatus;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record UserResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        Gender gender,
        String profileImage,
        String address,
        UserStatus status,
        boolean enabled,
        boolean emailVerified,
        LocalDateTime lastLogin,
        Role role,
        AuthProvider authProvider,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

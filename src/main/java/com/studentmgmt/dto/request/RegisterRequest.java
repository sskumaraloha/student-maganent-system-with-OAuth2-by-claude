package com.studentmgmt.dto.request;

import com.studentmgmt.enums.Gender;
import com.studentmgmt.enums.Role;
import com.studentmgmt.validation.ValidPassword;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record RegisterRequest(

        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
        String phone,

        @NotBlank(message = "Password is required")
        @ValidPassword
        String password,

        LocalDate dateOfBirth,

        Gender gender,

        String address,

        @NotNull(message = "Role is required")
        Role role
) {}

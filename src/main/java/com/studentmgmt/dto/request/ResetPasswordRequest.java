package com.studentmgmt.dto.request;

import com.studentmgmt.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(

        @NotBlank(message = "Token is required")
        String token,

        @NotBlank(message = "New password is required")
        @ValidPassword
        String newPassword,

        @NotBlank(message = "Confirm password is required")
        String confirmPassword
) {}

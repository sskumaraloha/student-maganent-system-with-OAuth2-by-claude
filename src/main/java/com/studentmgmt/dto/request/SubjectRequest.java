package com.studentmgmt.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SubjectRequest(

        @NotBlank(message = "Subject name is required")
        @Size(min = 2, max = 200)
        String name,

        @NotBlank(message = "Subject code is required")
        @Size(min = 2, max = 20)
        String code,

        String description,

        @Positive(message = "Credits must be positive")
        Integer credits
) {}

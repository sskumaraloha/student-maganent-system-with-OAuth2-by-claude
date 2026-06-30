package com.studentmgmt.dto.request;

import com.studentmgmt.enums.Gender;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.time.LocalDate;
import java.util.UUID;

@Builder
public record StudentRequest(

        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 100)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(min = 2, max = 100)
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
        String phone,

        LocalDate dateOfBirth,

        Gender gender,

        String address,

        String gradeLevel,

        String section,

        LocalDate enrollmentDate,

        String parentName,

        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
        String parentPhone,

        @Email(message = "Invalid parent email format")
        String parentEmail,

        String emergencyContact,

        String emergencyPhone,

        UUID classroomId
) {}

package com.studentmgmt.dto.request;

import com.studentmgmt.enums.Gender;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateProfileRequest(

        @Size(min = 2, max = 100)
        String firstName,

        @Size(min = 2, max = 100)
        String lastName,

        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
        String phone,

        LocalDate dateOfBirth,

        Gender gender,

        String address
) {}

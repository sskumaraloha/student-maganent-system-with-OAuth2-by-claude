package com.studentmgmt.dto.response;

import com.studentmgmt.enums.Gender;
import lombok.Builder;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Builder
public record TeacherResponse(
        UUID id,
        String employeeId,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        Gender gender,
        String profileImage,
        String address,
        String qualification,
        String specialization,
        LocalDate hireDate,
        String department,
        List<SubjectResponse> subjects
) {}

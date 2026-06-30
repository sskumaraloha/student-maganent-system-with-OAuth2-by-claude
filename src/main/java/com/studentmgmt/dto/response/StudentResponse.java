package com.studentmgmt.dto.response;

import com.studentmgmt.enums.Gender;
import lombok.Builder;

import java.time.LocalDate;
import java.util.UUID;

@Builder
public record StudentResponse(
        UUID id,
        String studentId,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        Gender gender,
        String profileImage,
        String address,
        String gradeLevel,
        String section,
        LocalDate enrollmentDate,
        LocalDate graduationDate,
        String parentName,
        String parentPhone,
        String parentEmail,
        String emergencyContact,
        String emergencyPhone,
        String classroomName
) {}

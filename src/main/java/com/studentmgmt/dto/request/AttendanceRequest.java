package com.studentmgmt.dto.request;

import com.studentmgmt.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record AttendanceRequest(

        @NotNull(message = "Student ID is required")
        UUID studentId,

        @NotNull(message = "Subject ID is required")
        UUID subjectId,

        @NotNull(message = "Attendance date is required")
        LocalDate attendanceDate,

        @NotNull(message = "Attendance status is required")
        AttendanceStatus status,

        String remarks
) {}

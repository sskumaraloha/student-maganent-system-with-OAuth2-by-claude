package com.studentmgmt.dto.response;

import com.studentmgmt.enums.AttendanceStatus;
import lombok.Builder;

import java.time.LocalDate;
import java.util.UUID;

@Builder
public record AttendanceResponse(
        UUID id,
        String studentName,
        String studentId,
        String subjectName,
        String subjectCode,
        String teacherName,
        LocalDate attendanceDate,
        AttendanceStatus status,
        String remarks
) {}

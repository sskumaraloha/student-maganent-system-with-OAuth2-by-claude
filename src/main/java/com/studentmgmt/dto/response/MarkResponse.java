package com.studentmgmt.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record MarkResponse(
        UUID id,
        String studentName,
        String studentId,
        String subjectName,
        String subjectCode,
        String teacherName,
        String examType,
        BigDecimal marksObtained,
        BigDecimal totalMarks,
        String grade,
        String remarks,
        String academicYear
) {}

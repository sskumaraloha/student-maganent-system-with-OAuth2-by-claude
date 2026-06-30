package com.studentmgmt.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record MarkRequest(

        @NotNull(message = "Student ID is required")
        UUID studentId,

        @NotNull(message = "Subject ID is required")
        UUID subjectId,

        @NotBlank(message = "Exam type is required")
        String examType,

        @NotNull(message = "Marks obtained is required")
        @DecimalMin(value = "0.0", message = "Marks cannot be negative")
        BigDecimal marksObtained,

        @NotNull(message = "Total marks is required")
        @DecimalMin(value = "1.0", message = "Total marks must be at least 1")
        BigDecimal totalMarks,

        String grade,

        String remarks,

        String academicYear
) {}

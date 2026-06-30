package com.studentmgmt.controller;

import com.studentmgmt.common.ApiResponse;
import com.studentmgmt.common.PageResponse;
import com.studentmgmt.constant.AppConstants;
import com.studentmgmt.dto.request.MarkRequest;
import com.studentmgmt.dto.response.MarkResponse;
import com.studentmgmt.service.MarkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(AppConstants.MARKS_PATH)
@RequiredArgsConstructor
@Tag(name = "Marks", description = "Marks management endpoints")
public class MarkController {

    private final MarkService markService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TEACHER')")
    @Operation(summary = "Add student marks")
    public ResponseEntity<ApiResponse<MarkResponse>> addMark(@Valid @RequestBody MarkRequest request) {
        MarkResponse response = markService.addMark(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Marks added successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TEACHER')")
    @Operation(summary = "Update student marks")
    public ResponseEntity<ApiResponse<MarkResponse>> updateMark(
            @PathVariable UUID id,
            @Valid @RequestBody MarkRequest request) {
        MarkResponse response = markService.updateMark(id, request);
        return ResponseEntity.ok(ApiResponse.success("Marks updated successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get mark by ID")
    public ResponseEntity<ApiResponse<MarkResponse>> getMarkById(@PathVariable UUID id) {
        MarkResponse response = markService.getMarkById(id);
        return ResponseEntity.ok(ApiResponse.success("Mark retrieved successfully", response));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'PRINCIPAL', 'TEACHER', 'STUDENT')")
    @Operation(summary = "Get student marks")
    public ResponseEntity<ApiResponse<PageResponse<MarkResponse>>> getStudentMarks(
            @PathVariable UUID studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<MarkResponse> response = markService.getStudentMarks(studentId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("Marks retrieved successfully", response));
    }

    @GetMapping("/student/{studentId}/subject/{subjectId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'PRINCIPAL', 'TEACHER', 'STUDENT')")
    @Operation(summary = "Get student marks by subject")
    public ResponseEntity<ApiResponse<PageResponse<MarkResponse>>> getStudentMarksBySubject(
            @PathVariable UUID studentId,
            @PathVariable UUID subjectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<MarkResponse> response = markService.getStudentMarksBySubject(
                studentId, subjectId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("Marks retrieved successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Delete mark")
    public ResponseEntity<ApiResponse<Void>> deleteMark(@PathVariable UUID id) {
        markService.deleteMark(id);
        return ResponseEntity.ok(ApiResponse.success("Mark deleted successfully"));
    }
}

package com.studentmgmt.service;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.dto.request.AttendanceRequest;
import com.studentmgmt.dto.response.AttendanceResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.UUID;

public interface AttendanceService {

    AttendanceResponse markAttendance(AttendanceRequest request);

    AttendanceResponse updateAttendance(UUID id, AttendanceRequest request);

    AttendanceResponse getAttendanceById(UUID id);

    PageResponse<AttendanceResponse> getStudentAttendance(UUID studentId, Pageable pageable);

    PageResponse<AttendanceResponse> getStudentAttendanceBetweenDates(
            UUID studentId, LocalDate from, LocalDate to, Pageable pageable);
}

package com.studentmgmt.service.impl;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.dto.request.AttendanceRequest;
import com.studentmgmt.dto.response.AttendanceResponse;
import com.studentmgmt.entity.Attendance;
import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.Subject;
import com.studentmgmt.entity.Teacher;
import com.studentmgmt.exception.BusinessException;
import com.studentmgmt.exception.EntityNotFoundException;
import com.studentmgmt.mapper.AttendanceMapper;
import com.studentmgmt.repository.AttendanceRepository;
import com.studentmgmt.repository.StudentRepository;
import com.studentmgmt.repository.SubjectRepository;
import com.studentmgmt.repository.TeacherRepository;
import com.studentmgmt.security.UserPrincipal;
import com.studentmgmt.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final AttendanceMapper attendanceMapper;

    @Override
    @Transactional
    public AttendanceResponse markAttendance(AttendanceRequest request) {
        if (attendanceRepository.findByStudentIdAndSubjectIdAndAttendanceDate(
                request.studentId(), request.subjectId(), request.attendanceDate()).isPresent()) {
            throw new BusinessException("Attendance already marked for this student, subject, and date");
        }

        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new EntityNotFoundException("Student", request.studentId()));
        Subject subject = subjectRepository.findById(request.subjectId())
                .orElseThrow(() -> new EntityNotFoundException("Subject", request.subjectId()));
        Teacher teacher = getCurrentTeacher();

        Attendance attendance = Attendance.builder()
                .student(student)
                .subject(subject)
                .teacher(teacher)
                .attendanceDate(request.attendanceDate())
                .status(request.status())
                .remarks(request.remarks())
                .build();

        attendance = attendanceRepository.save(attendance);
        return attendanceMapper.toResponse(attendance);
    }

    @Override
    @Transactional
    public AttendanceResponse updateAttendance(UUID id, AttendanceRequest request) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Attendance", id));
        attendance.setStatus(request.status());
        attendance.setRemarks(request.remarks());
        attendance = attendanceRepository.save(attendance);
        return attendanceMapper.toResponse(attendance);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceResponse getAttendanceById(UUID id) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Attendance", id));
        return attendanceMapper.toResponse(attendance);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponse> getStudentAttendance(UUID studentId, Pageable pageable) {
        Page<AttendanceResponse> page = attendanceRepository.findByStudentId(studentId, pageable)
                .map(attendanceMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponse> getStudentAttendanceBetweenDates(
            UUID studentId, LocalDate from, LocalDate to, Pageable pageable) {
        Page<AttendanceResponse> page = attendanceRepository
                .findByStudentIdAndAttendanceDateBetween(studentId, from, to, pageable)
                .map(attendanceMapper::toResponse);
        return PageResponse.of(page);
    }

    private Teacher getCurrentTeacher() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return teacherRepository.findByUserId(userPrincipal.getId())
                .orElseThrow(() -> new EntityNotFoundException("Teacher profile not found"));
    }
}

package com.studentmgmt.service.impl;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.dto.request.MarkRequest;
import com.studentmgmt.dto.response.MarkResponse;
import com.studentmgmt.entity.Mark;
import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.Subject;
import com.studentmgmt.entity.Teacher;
import com.studentmgmt.exception.BusinessException;
import com.studentmgmt.exception.EntityNotFoundException;
import com.studentmgmt.mapper.MarkMapper;
import com.studentmgmt.repository.MarkRepository;
import com.studentmgmt.repository.StudentRepository;
import com.studentmgmt.repository.SubjectRepository;
import com.studentmgmt.repository.TeacherRepository;
import com.studentmgmt.security.UserPrincipal;
import com.studentmgmt.service.MarkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MarkServiceImpl implements MarkService {

    private final MarkRepository markRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final MarkMapper markMapper;

    @Override
    @Transactional
    public MarkResponse addMark(MarkRequest request) {
        if (markRepository.existsByStudentIdAndSubjectIdAndExamType(
                request.studentId(), request.subjectId(), request.examType())) {
            throw new BusinessException("Marks already recorded for this student, subject, and exam type");
        }

        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new EntityNotFoundException("Student", request.studentId()));
        Subject subject = subjectRepository.findById(request.subjectId())
                .orElseThrow(() -> new EntityNotFoundException("Subject", request.subjectId()));
        Teacher teacher = getCurrentTeacher();

        Mark mark = Mark.builder()
                .student(student)
                .subject(subject)
                .teacher(teacher)
                .examType(request.examType())
                .marksObtained(request.marksObtained())
                .totalMarks(request.totalMarks())
                .grade(request.grade())
                .remarks(request.remarks())
                .academicYear(request.academicYear())
                .build();

        mark = markRepository.save(mark);
        return markMapper.toResponse(mark);
    }

    @Override
    @Transactional
    public MarkResponse updateMark(UUID id, MarkRequest request) {
        Mark mark = markRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Mark", id));
        mark.setMarksObtained(request.marksObtained());
        mark.setTotalMarks(request.totalMarks());
        mark.setGrade(request.grade());
        mark.setRemarks(request.remarks());
        mark = markRepository.save(mark);
        return markMapper.toResponse(mark);
    }

    @Override
    @Transactional(readOnly = true)
    public MarkResponse getMarkById(UUID id) {
        Mark mark = markRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Mark", id));
        return markMapper.toResponse(mark);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MarkResponse> getStudentMarks(UUID studentId, Pageable pageable) {
        Page<MarkResponse> page = markRepository.findByStudentId(studentId, pageable)
                .map(markMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MarkResponse> getStudentMarksBySubject(UUID studentId, UUID subjectId, Pageable pageable) {
        Page<MarkResponse> page = markRepository.findByStudentIdAndSubjectId(studentId, subjectId, pageable)
                .map(markMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional
    public void deleteMark(UUID id) {
        Mark mark = markRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Mark", id));
        markRepository.delete(mark);
    }

    private Teacher getCurrentTeacher() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return teacherRepository.findByUserId(userPrincipal.getId())
                .orElseThrow(() -> new EntityNotFoundException("Teacher profile not found"));
    }
}

package com.studentmgmt.service.impl;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.dto.request.TeacherRequest;
import com.studentmgmt.dto.response.TeacherResponse;
import com.studentmgmt.entity.Subject;
import com.studentmgmt.entity.Teacher;
import com.studentmgmt.entity.User;
import com.studentmgmt.enums.AuthProvider;
import com.studentmgmt.enums.Role;
import com.studentmgmt.enums.UserStatus;
import com.studentmgmt.exception.DuplicateResourceException;
import com.studentmgmt.exception.EntityNotFoundException;
import com.studentmgmt.mapper.TeacherMapper;
import com.studentmgmt.repository.SubjectRepository;
import com.studentmgmt.repository.TeacherRepository;
import com.studentmgmt.repository.UserRepository;
import com.studentmgmt.security.UserPrincipal;
import com.studentmgmt.service.TeacherService;
import com.studentmgmt.util.IdGeneratorUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    @CacheEvict(value = "teachers", allEntries = true)
    public TeacherResponse createTeacher(TeacherRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Teacher", "email", request.email());
        }

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .dateOfBirth(request.dateOfBirth())
                .gender(request.gender())
                .address(request.address())
                .role(Role.TEACHER)
                .status(UserStatus.ACTIVE)
                .enabled(true)
                .emailVerified(false)
                .authProvider(AuthProvider.LOCAL)
                .build();
        user = userRepository.save(user);

        List<Subject> subjects = new ArrayList<>();
        if (request.subjectIds() != null && !request.subjectIds().isEmpty()) {
            subjects = subjectRepository.findByIdIn(request.subjectIds());
        }

        Teacher teacher = Teacher.builder()
                .user(user)
                .employeeId(IdGeneratorUtil.generateEmployeeId())
                .qualification(request.qualification())
                .specialization(request.specialization())
                .hireDate(request.hireDate())
                .department(request.department())
                .subjects(subjects)
                .build();

        teacher = teacherRepository.save(teacher);
        log.info("Teacher created with ID: {}", teacher.getEmployeeId());
        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional
    @CacheEvict(value = "teachers", allEntries = true)
    public TeacherResponse updateTeacher(UUID id, TeacherRequest request) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher", id));

        User user = teacher.getUser();
        if (request.firstName() != null) user.setFirstName(request.firstName());
        if (request.lastName() != null) user.setLastName(request.lastName());
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.dateOfBirth() != null) user.setDateOfBirth(request.dateOfBirth());
        if (request.gender() != null) user.setGender(request.gender());
        if (request.address() != null) user.setAddress(request.address());
        userRepository.save(user);

        if (request.qualification() != null) teacher.setQualification(request.qualification());
        if (request.specialization() != null) teacher.setSpecialization(request.specialization());
        if (request.hireDate() != null) teacher.setHireDate(request.hireDate());
        if (request.department() != null) teacher.setDepartment(request.department());

        if (request.subjectIds() != null) {
            List<Subject> subjects = subjectRepository.findByIdIn(request.subjectIds());
            teacher.setSubjects(subjects);
        }

        teacher = teacherRepository.save(teacher);
        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "teachers", key = "#id")
    public TeacherResponse getTeacherById(UUID id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher", id));
        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TeacherResponse> getAllTeachers(Pageable pageable) {
        Page<TeacherResponse> page = teacherRepository.findAll(pageable)
                .map(teacherMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TeacherResponse> searchTeachers(String query, Pageable pageable) {
        Page<TeacherResponse> page = teacherRepository.searchTeachers(query, pageable)
                .map(teacherMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional
    @CacheEvict(value = "teachers", allEntries = true)
    public void deleteTeacher(UUID id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher", id));
        teacherRepository.delete(teacher);
        log.info("Teacher deleted: {}", teacher.getEmployeeId());
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Teacher teacher = teacherRepository.findByUserId(userPrincipal.getId())
                .orElseThrow(() -> new EntityNotFoundException("Teacher profile not found"));
        return teacherMapper.toResponse(teacher);
    }
}

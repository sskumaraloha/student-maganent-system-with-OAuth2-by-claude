package com.studentmgmt.service.impl;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.dto.request.StudentRequest;
import com.studentmgmt.dto.response.StudentResponse;
import com.studentmgmt.entity.Classroom;
import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.User;
import com.studentmgmt.enums.AuthProvider;
import com.studentmgmt.enums.Role;
import com.studentmgmt.enums.UserStatus;
import com.studentmgmt.exception.DuplicateResourceException;
import com.studentmgmt.exception.EntityNotFoundException;
import com.studentmgmt.mapper.StudentMapper;
import com.studentmgmt.repository.ClassroomRepository;
import com.studentmgmt.repository.StudentRepository;
import com.studentmgmt.repository.UserRepository;
import com.studentmgmt.security.UserPrincipal;
import com.studentmgmt.service.StudentService;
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

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final ClassroomRepository classroomRepository;
    private final StudentMapper studentMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    @CacheEvict(value = "students", allEntries = true)
    public StudentResponse createStudent(StudentRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Student", "email", request.email());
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
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .enabled(true)
                .emailVerified(false)
                .authProvider(AuthProvider.LOCAL)
                .build();
        user = userRepository.save(user);

        Classroom classroom = null;
        if (request.classroomId() != null) {
            classroom = classroomRepository.findById(request.classroomId())
                    .orElseThrow(() -> new EntityNotFoundException("Classroom", request.classroomId()));
        }

        Student student = Student.builder()
                .user(user)
                .studentId(IdGeneratorUtil.generateStudentId())
                .enrollmentDate(request.enrollmentDate())
                .gradeLevel(request.gradeLevel())
                .section(request.section())
                .parentName(request.parentName())
                .parentPhone(request.parentPhone())
                .parentEmail(request.parentEmail())
                .emergencyContact(request.emergencyContact())
                .emergencyPhone(request.emergencyPhone())
                .classroom(classroom)
                .build();

        student = studentRepository.save(student);
        log.info("Student created with ID: {}", student.getStudentId());
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional
    @CacheEvict(value = "students", allEntries = true)
    public StudentResponse updateStudent(UUID id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student", id));

        User user = student.getUser();
        user.setFirstName(request.firstName() != null ? request.firstName() : user.getFirstName());
        user.setLastName(request.lastName() != null ? request.lastName() : user.getLastName());
        user.setPhone(request.phone() != null ? request.phone() : user.getPhone());
        user.setDateOfBirth(request.dateOfBirth() != null ? request.dateOfBirth() : user.getDateOfBirth());
        user.setGender(request.gender() != null ? request.gender() : user.getGender());
        user.setAddress(request.address() != null ? request.address() : user.getAddress());
        userRepository.save(user);

        student.setGradeLevel(request.gradeLevel() != null ? request.gradeLevel() : student.getGradeLevel());
        student.setSection(request.section() != null ? request.section() : student.getSection());
        student.setParentName(request.parentName() != null ? request.parentName() : student.getParentName());
        student.setParentPhone(request.parentPhone() != null ? request.parentPhone() : student.getParentPhone());
        student.setParentEmail(request.parentEmail() != null ? request.parentEmail() : student.getParentEmail());
        student.setEmergencyContact(request.emergencyContact() != null ? request.emergencyContact() : student.getEmergencyContact());
        student.setEmergencyPhone(request.emergencyPhone() != null ? request.emergencyPhone() : student.getEmergencyPhone());

        if (request.classroomId() != null) {
            Classroom classroom = classroomRepository.findById(request.classroomId())
                    .orElseThrow(() -> new EntityNotFoundException("Classroom", request.classroomId()));
            student.setClassroom(classroom);
        }

        student = studentRepository.save(student);
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "students", key = "#id")
    public StudentResponse getStudentById(UUID id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student", id));
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentByStudentId(String studentId) {
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with student ID: " + studentId));
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> getAllStudents(Pageable pageable) {
        Page<StudentResponse> page = studentRepository.findAll(pageable)
                .map(studentMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> searchStudents(String query, Pageable pageable) {
        Page<StudentResponse> page = studentRepository.searchStudents(query, pageable)
                .map(studentMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional
    @CacheEvict(value = "students", allEntries = true)
    public void deleteStudent(UUID id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student", id));
        studentRepository.delete(student);
        log.info("Student deleted: {}", student.getStudentId());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Student student = studentRepository.findByUserId(userPrincipal.getId())
                .orElseThrow(() -> new EntityNotFoundException("Student profile not found"));
        return studentMapper.toResponse(student);
    }
}

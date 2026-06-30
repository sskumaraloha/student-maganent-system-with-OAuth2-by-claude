package com.studentmgmt.service;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.dto.request.StudentRequest;
import com.studentmgmt.dto.response.StudentResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface StudentService {

    StudentResponse createStudent(StudentRequest request);

    StudentResponse updateStudent(UUID id, StudentRequest request);

    StudentResponse getStudentById(UUID id);

    StudentResponse getStudentByStudentId(String studentId);

    PageResponse<StudentResponse> getAllStudents(Pageable pageable);

    PageResponse<StudentResponse> searchStudents(String query, Pageable pageable);

    void deleteStudent(UUID id);

    StudentResponse getMyProfile();
}

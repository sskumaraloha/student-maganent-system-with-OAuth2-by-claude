package com.studentmgmt.service;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.dto.request.TeacherRequest;
import com.studentmgmt.dto.response.TeacherResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface TeacherService {

    TeacherResponse createTeacher(TeacherRequest request);

    TeacherResponse updateTeacher(UUID id, TeacherRequest request);

    TeacherResponse getTeacherById(UUID id);

    PageResponse<TeacherResponse> getAllTeachers(Pageable pageable);

    PageResponse<TeacherResponse> searchTeachers(String query, Pageable pageable);

    void deleteTeacher(UUID id);

    TeacherResponse getMyProfile();
}

package com.studentmgmt.service;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.dto.request.SubjectRequest;
import com.studentmgmt.dto.response.SubjectResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface SubjectService {

    SubjectResponse createSubject(SubjectRequest request);

    SubjectResponse updateSubject(UUID id, SubjectRequest request);

    SubjectResponse getSubjectById(UUID id);

    List<SubjectResponse> getAllSubjects();

    PageResponse<SubjectResponse> getAllSubjectsPaged(Pageable pageable);

    void deleteSubject(UUID id);
}

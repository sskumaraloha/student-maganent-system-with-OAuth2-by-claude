package com.studentmgmt.service;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.dto.request.MarkRequest;
import com.studentmgmt.dto.response.MarkResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface MarkService {

    MarkResponse addMark(MarkRequest request);

    MarkResponse updateMark(UUID id, MarkRequest request);

    MarkResponse getMarkById(UUID id);

    PageResponse<MarkResponse> getStudentMarks(UUID studentId, Pageable pageable);

    PageResponse<MarkResponse> getStudentMarksBySubject(UUID studentId, UUID subjectId, Pageable pageable);

    void deleteMark(UUID id);
}

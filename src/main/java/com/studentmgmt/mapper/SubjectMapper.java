package com.studentmgmt.mapper;

import com.studentmgmt.dto.request.SubjectRequest;
import com.studentmgmt.dto.response.SubjectResponse;
import com.studentmgmt.entity.Subject;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SubjectMapper {

    SubjectResponse toResponse(Subject subject);

    Subject toEntity(SubjectRequest request);

    void updateEntityFromRequest(SubjectRequest request, @MappingTarget Subject subject);
}

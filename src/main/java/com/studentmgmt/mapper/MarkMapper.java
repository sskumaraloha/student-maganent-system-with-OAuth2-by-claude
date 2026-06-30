package com.studentmgmt.mapper;

import com.studentmgmt.dto.response.MarkResponse;
import com.studentmgmt.entity.Mark;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MarkMapper {

    @Mapping(target = "studentName", expression = "java(mark.getStudent().getUser().getFullName())")
    @Mapping(target = "studentId", source = "student.studentId")
    @Mapping(target = "subjectName", source = "subject.name")
    @Mapping(target = "subjectCode", source = "subject.code")
    @Mapping(target = "teacherName", expression = "java(mark.getTeacher().getUser().getFullName())")
    MarkResponse toResponse(Mark mark);
}

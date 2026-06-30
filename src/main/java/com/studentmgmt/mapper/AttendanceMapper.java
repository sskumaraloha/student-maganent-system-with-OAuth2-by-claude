package com.studentmgmt.mapper;

import com.studentmgmt.dto.response.AttendanceResponse;
import com.studentmgmt.entity.Attendance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttendanceMapper {

    @Mapping(target = "studentName", expression = "java(attendance.getStudent().getUser().getFullName())")
    @Mapping(target = "studentId", source = "student.studentId")
    @Mapping(target = "subjectName", source = "subject.name")
    @Mapping(target = "subjectCode", source = "subject.code")
    @Mapping(target = "teacherName", expression = "java(attendance.getTeacher().getUser().getFullName())")
    AttendanceResponse toResponse(Attendance attendance);
}

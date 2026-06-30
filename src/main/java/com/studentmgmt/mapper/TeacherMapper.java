package com.studentmgmt.mapper;

import com.studentmgmt.dto.response.TeacherResponse;
import com.studentmgmt.entity.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {SubjectMapper.class})
public interface TeacherMapper {

    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "dateOfBirth", source = "user.dateOfBirth")
    @Mapping(target = "gender", source = "user.gender")
    @Mapping(target = "profileImage", source = "user.profileImage")
    @Mapping(target = "address", source = "user.address")
    TeacherResponse toResponse(Teacher teacher);
}

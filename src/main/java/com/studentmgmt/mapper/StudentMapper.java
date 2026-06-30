package com.studentmgmt.mapper;

import com.studentmgmt.dto.response.StudentResponse;
import com.studentmgmt.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "dateOfBirth", source = "user.dateOfBirth")
    @Mapping(target = "gender", source = "user.gender")
    @Mapping(target = "profileImage", source = "user.profileImage")
    @Mapping(target = "address", source = "user.address")
    @Mapping(target = "classroomName", expression = "java(student.getClassroom() != null ? student.getClassroom().getName() : null)")
    StudentResponse toResponse(Student student);
}

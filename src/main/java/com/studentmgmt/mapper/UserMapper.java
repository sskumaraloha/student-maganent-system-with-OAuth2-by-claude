package com.studentmgmt.mapper;

import com.studentmgmt.dto.response.UserResponse;
import com.studentmgmt.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}

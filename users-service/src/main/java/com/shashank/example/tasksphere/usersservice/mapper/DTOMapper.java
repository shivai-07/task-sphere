package com.shashank.example.tasksphere.usersservice.mapper;

import com.shashank.example.tasksphere.usersservice.dto.UserResponse;
import com.shashank.example.tasksphere.usersservice.entity.User;

public class DTOMapper {

    private DTOMapper() {}

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                ""
        );
    }
}

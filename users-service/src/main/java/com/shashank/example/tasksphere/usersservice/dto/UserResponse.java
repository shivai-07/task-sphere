package com.shashank.example.tasksphere.usersservice.dto;

import com.shashank.example.tasksphere.usersservice.enums.UserRole;

public record UserResponse(
        Long id,
        String username,
        String email,
        UserRole role,
        String message

) {

    public UserResponse message(String message) {
        return new UserResponse(this.id, this.username, this.email, this.role, message);
    }
}

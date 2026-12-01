package com.example.springbootdemo.dto;

import com.example.springbootdemo.entity.User;

public record UserResponse(Long userId, String fullName, String username, String email) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getUsername(), u.getEmail());
    }
}

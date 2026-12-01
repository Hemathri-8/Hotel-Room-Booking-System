package com.example.springbootdemo.dto;

import com.example.springbootdemo.entity.User;

public record AuthResponse(
        String message,
        String token,
        String tokenType,
        Long userId,
        String fullName,
        String username,
        String email) {

    public static AuthResponse of(User u, String token) {
        return new AuthResponse("Login successful. Welcome, " + u.getFullName() + "!",
                token, "Bearer", u.getId(), u.getFullName(), u.getUsername(), u.getEmail());
    }
}

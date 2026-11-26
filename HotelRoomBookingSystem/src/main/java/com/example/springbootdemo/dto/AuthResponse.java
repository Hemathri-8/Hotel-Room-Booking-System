package com.example.springbootdemo.dto;

public class AuthResponse {
    private String token;
    private String email;
    private String message;

    public AuthResponse(String token, String email, String message) {
        this.token = token;
        this.email = email;
        this.message = message;
    }

    public String getToken() {
        return token;
    }
    public String getEmail() {
        return email;
    }
    public String getMessage() {
        return message;
    }
}

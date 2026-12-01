package com.example.springbootdemo.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        // Accepts either {"usernameOrEmail": "..."} or the old {"email": "..."} field
        @NotBlank(message = "Username or email is required")
        @JsonAlias({"email", "username"})
        String usernameOrEmail,

        @NotBlank(message = "Password is required")
        String password) {
}

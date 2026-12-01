package com.example.springbootdemo.controller;

import com.example.springbootdemo.dto.UserResponse;
import com.example.springbootdemo.exception.ApiException;
import com.example.springbootdemo.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Details of the currently logged-in user, read fresh from the database using the JWT
    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .map(UserResponse::from)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }
}

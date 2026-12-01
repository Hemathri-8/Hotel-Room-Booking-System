package com.example.springbootdemo.controller;

import com.example.springbootdemo.dto.*;
import com.example.springbootdemo.entity.User;
import com.example.springbootdemo.exception.ApiException;
import com.example.springbootdemo.repository.UserRepository;
import com.example.springbootdemo.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin("*")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // 1. SIGNUP (Register)
    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        String fullName = request.fullName().trim();
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (!request.password().equals(request.confirmPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Validation failed. Please fix the errors below.",
                    Map.of("confirmPassword", "Password and confirm password do not match"));
        }

        // Report every duplicate at once so the client can fix them in one go
        Map<String, String> duplicates = new LinkedHashMap<>();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            duplicates.put("username", "Username '" + username + "' is already taken");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            duplicates.put("email", "An account with this email already exists");
        }
        if (!duplicates.isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Registration failed: username or email already in use.", duplicates);
        }

        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password())); // BCrypt hash, never plain text

        User saved = userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new SignupResponse("Registration successful. You can now log in.", UserResponse.from(saved)));
    }

    // 2. LOGIN (Authenticate & Issue JWT) - accepts username OR email
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        String identifier = request.usernameOrEmail().trim();

        Optional<User> found = identifier.contains("@")
                ? userRepository.findByEmailIgnoreCase(identifier)
                : userRepository.findByUsernameIgnoreCase(identifier);

        // Same message for "no such user" and "wrong password" so accounts can't be probed
        User user = found
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username/email or password"));

        String token = jwtUtil.generateToken(user);
        return ResponseEntity.ok(AuthResponse.of(user, token));
    }
}

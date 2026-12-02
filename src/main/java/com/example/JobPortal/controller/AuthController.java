package com.example.JobPortal.controller;

import com.example.JobPortal.model.User;
import com.example.JobPortal.service.UserService;
import com.example.JobPortal.security.JwtUtil;
import com.example.JobPortal.dto.AuthRequest;
import com.example.JobPortal.dto.AuthResponse;
import com.example.JobPortal.dto.RegisterRequest;
import com.example.JobPortal.dto.RegisterResponse;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    // Register endpoint
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        User user = userService.registerUser(
                request.getUsername(),
                request.getPassword());

        RegisterResponse response = new RegisterResponse(
                user.getId(),
                user.getUsername(),
                user.getRole());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Login endpoint
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {

        Optional<User> userOpt = userService.authenticate(
                request.getUsername(),
                request.getPassword());

        // Authentication failed
        if (userOpt.isEmpty()) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message",
                            "Invalid username or password"));
        }

        // Authentication successful
        User user = userOpt.get();

        AuthResponse response = new AuthResponse(
                jwtUtil.generateToken(user));

        return ResponseEntity.ok(response);
    }
}

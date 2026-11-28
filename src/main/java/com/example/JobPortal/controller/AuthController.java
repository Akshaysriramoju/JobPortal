package com.example.JobPortal.controller;

import com.example.JobPortal.model.User;
import com.example.JobPortal.service.UserService;
import com.example.JobPortal.security.JwtUtil;
import com.example.JobPortal.dto.AuthRequest;
import com.example.JobPortal.dto.AuthResponse;
import com.example.JobPortal.dto.RegisterRequest;
import com.example.JobPortal.dto.RegisterResponse;

import jakarta.validation.Valid;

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
    public AuthResponse login(@RequestBody AuthRequest request) {
        return userService.authenticate(request.getUsername(), request.getPassword())
                .map(user -> new AuthResponse(jwtUtil.generateToken(user)))
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));
    }
}

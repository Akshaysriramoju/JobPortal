package com.example.JobPortal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50,
          message = "Username must contain 3 to 50 characters")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 64,
          message = "Password must contain 8 to 64 characters")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
package com.fintrust.controller;

import com.fintrust.dto.ApiResponse;
import com.fintrust.dto.AuthResponse;
import com.fintrust.dto.LoginRequest;
import com.fintrust.dto.RegisterRequest;
import com.fintrust.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        try {
            AuthResponse response = authService.register(request);
            ApiResponse<AuthResponse> apiResponse = new ApiResponse<>(true, "Registration successful", response);
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<AuthResponse> apiResponse = new ApiResponse<>(false, e.getMessage());
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            ApiResponse<AuthResponse> apiResponse = new ApiResponse<>(true, "Login successful", response);
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            System.err.println("Login error: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            ApiResponse<AuthResponse> apiResponse = new ApiResponse<>(false, "Invalid username or password");
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }
}

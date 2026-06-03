package com.portal.devconnect.controller;

import com.portal.devconnect.dto.auth.AuthResponse;
import com.portal.devconnect.dto.auth.ForgotPasswordConfirmRequest;
import com.portal.devconnect.dto.auth.ForgotPasswordRequest;
import com.portal.devconnect.dto.auth.LoginRequest;
import com.portal.devconnect.dto.auth.RegisterRequest;
import com.portal.devconnect.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Developer registration and login")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register developer account")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login developer account")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/forgot-password/request")
    @Operation(summary = "Request password reset code")
    public ResponseEntity<Map<String, String>> requestForgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.requestPasswordReset(request);
        return ResponseEntity.ok(Map.of("message", "If the account exists, a reset code has been issued."));
    }

    @PostMapping("/forgot-password/confirm")
    @Operation(summary = "Confirm password reset using reset code")
    public ResponseEntity<Map<String, String>> confirmForgotPassword(@Valid @RequestBody ForgotPasswordConfirmRequest request) {
        authService.confirmPasswordReset(request);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }
}

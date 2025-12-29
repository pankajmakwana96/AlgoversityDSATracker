package com.dsaprep.api.controller;

import com.dsaprep.api.dto.request.LoginRequest;
import com.dsaprep.api.dto.request.RefreshTokenRequest;
import com.dsaprep.api.dto.request.RegisterRequest;
import com.dsaprep.api.dto.response.ApiResponse;
import com.dsaprep.api.dto.response.AuthResponse;
import com.dsaprep.api.service.AuthService;
import com.dsaprep.api.util.AppConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for authentication endpoints
 * Handles registration, login, token refresh, and logout
 */
@Slf4j
@RestController
@RequestMapping(AppConstants.API_V1 + "/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user authentication and authorization")
public class AuthController {

    private final AuthService authService;

    /**
     * Register a new user
     */
    @PostMapping("/register")
    @Operation(
            summary = "Register new user",
            description = "Create a new user account with email and password. Returns JWT tokens upon successful registration."
    )
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration request for email: {}", request.getEmail());

        AuthResponse authResponse = authService.register(request);

        ApiResponse<AuthResponse> response = ApiResponse.success(
                "User registered successfully",
                authResponse
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Login with email and password
     */
    @PostMapping("/login")
    @Operation(
            summary = "Login",
            description = "Authenticate user with email and password. Returns JWT access and refresh tokens."
    )
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login request for email: {}", request.getEmail());

        AuthResponse authResponse = authService.login(request);

        ApiResponse<AuthResponse> response = ApiResponse.success(
                "Login successful",
                authResponse
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Refresh access token
     */
    @PostMapping("/refresh")
    @Operation(
            summary = "Refresh access token",
            description = "Get a new access token using a valid refresh token"
    )
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Token refresh request");

        AuthResponse authResponse = authService.refreshAccessToken(request.getRefreshToken());

        ApiResponse<AuthResponse> response = ApiResponse.success(
                "Token refreshed successfully",
                authResponse
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Logout user
     */
    @PostMapping("/logout")
    @Operation(
            summary = "Logout",
            description = "Invalidate refresh token and logout user"
    )
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Logout request");

        authService.logout(request.getRefreshToken());

        ApiResponse<Void> response = ApiResponse.success("Logged out successfully", null);

        return ResponseEntity.ok(response);
    }
}

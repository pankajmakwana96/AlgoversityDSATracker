package com.dsaprep.api.controller;

import com.dsaprep.api.dto.response.ApiResponse;
import com.dsaprep.api.dto.response.UserResponse;
import com.dsaprep.api.security.UserPrincipal;
import com.dsaprep.api.service.UserService;
import com.dsaprep.api.util.AppConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller for user profile management
 */
@Slf4j
@RestController
@RequestMapping(AppConstants.API_V1 + "/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints for managing user profiles")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final UserService userService;

    /**
     * Get current user's profile
     */
    @GetMapping("/me")
    @Operation(
            summary = "Get current user profile",
            description = "Retrieve the authenticated user's profile information"
    )
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("Fetching profile for user: {}", userPrincipal.getId());

        UserResponse userResponse = userService.getCurrentUserProfile(userPrincipal.getId());

        ApiResponse<UserResponse> response = ApiResponse.success(userResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Update current user's profile
     */
    @PutMapping("/me")
    @Operation(
            summary = "Update user profile",
            description = "Update the authenticated user's profile information (name, avatar)"
    )
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String avatarUrl) {

        log.info("Updating profile for user: {}", userPrincipal.getId());

        UserResponse userResponse = userService.updateProfile(
                userPrincipal.getId(),
                name,
                avatarUrl
        );

        ApiResponse<UserResponse> response = ApiResponse.success(
                "Profile updated successfully",
                userResponse
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Delete current user's account
     */
    @DeleteMapping("/me")
    @Operation(
            summary = "Delete user account",
            description = "Permanently delete the authenticated user's account"
    )
    public ResponseEntity<ApiResponse<Void>> deleteAccount(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("Deleting account for user: {}", userPrincipal.getId());

        userService.deleteAccount(userPrincipal.getId());

        ApiResponse<Void> response = ApiResponse.success("Account deleted successfully", null);

        return ResponseEntity.ok(response);
    }
}

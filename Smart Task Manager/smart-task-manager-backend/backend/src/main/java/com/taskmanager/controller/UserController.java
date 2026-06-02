package com.taskmanager.controller;

import com.taskmanager.dto.request.UpdateProfileRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ====================================================
 * UserController - User Profile Endpoints
 * ====================================================
 *
 * Protected endpoints for managing the authenticated user's profile.
 * Also returns task statistics for the dashboard.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    /**
     * GET /api/users/profile
     *
     * Get the current user's profile with task statistics.
     * Used to populate the dashboard summary cards.
     */
    @GetMapping("/profile")
    @Operation(summary = "Get current user profile",
               description = "Returns user info plus task statistics")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile() {

        UserResponse user = userService.getCurrentUserProfile();

        return ResponseEntity.ok(
                ApiResponse.success("Profile retrieved successfully", user)
        );
    }

    /**
     * PUT /api/users/profile
     *
     * Update the current user's profile.
     * Only provided fields are updated (partial update).
     */
    @PutMapping("/profile")
    @Operation(summary = "Update user profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request) {

        UserResponse user = userService.updateProfile(request);

        return ResponseEntity.ok(
                ApiResponse.success("Profile updated successfully", user)
        );
    }
}

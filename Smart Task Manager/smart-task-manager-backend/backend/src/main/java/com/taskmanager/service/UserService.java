package com.taskmanager.service;

import com.taskmanager.dto.request.UpdateProfileRequest;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.Task.TaskStatus;
import com.taskmanager.entity.User;
import com.taskmanager.exception.EmailAlreadyExistsException;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ====================================================
 * UserService - User Profile Management
 * ====================================================
 *
 * Handles user profile operations:
 * - Get current user's profile with statistics
 * - Update user information
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    /**
     * Get the current user's profile with task statistics.
     * Used for the dashboard summary cards.
     */
    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        User user = getCurrentUser();
        return buildUserResponse(user);
    }

    /**
     * Update the current user's profile.
     * Only updates fields that are provided (not null).
     */
    public UserResponse updateProfile(UpdateProfileRequest request) {
        User user = getCurrentUser();

        // Check if new email is already taken by someone else
        if (request.getEmail() != null
                && !request.getEmail().equals(user.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already in use: " + request.getEmail());
        }

        // Update only provided fields
        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            user.setEmail(request.getEmail());
        }

        User updatedUser = userRepository.save(user);
        return buildUserResponse(updatedUser);
    }

    // ====================================================
    // HELPERS
    // ====================================================

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /**
     * Build UserResponse with statistics from the TaskRepository.
     * This demonstrates how to enrich a response with aggregated data.
     */
    private UserResponse buildUserResponse(User user) {
        // Count tasks by status using our custom repository methods
        long totalTasks      = taskRepository.countByUser(user);
        long completedTasks  = taskRepository.countByUserAndStatus(user, TaskStatus.COMPLETED);
        long pendingTasks    = taskRepository.countByUserAndStatus(user, TaskStatus.PENDING);
        long inProgressTasks = taskRepository.countByUserAndStatus(user, TaskStatus.IN_PROGRESS);

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .totalTasks((int) totalTasks)
                .completedTasks((int) completedTasks)
                .pendingTasks((int) pendingTasks)
                .inProgressTasks((int) inProgressTasks)
                .build();
    }
}

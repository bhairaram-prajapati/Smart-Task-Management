package com.taskmanager.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * UserResponse DTO
 *
 * Safe representation of a User for API responses.
 * Notice: NO password field! We never send the password hash
 * back to the client — that would be a security vulnerability.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Statistics — calculated in service layer
    private int totalTasks;
    private int completedTasks;
    private int pendingTasks;
    private int inProgressTasks;
}

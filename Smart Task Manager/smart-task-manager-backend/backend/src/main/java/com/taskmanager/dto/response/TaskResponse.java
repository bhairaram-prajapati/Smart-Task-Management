package com.taskmanager.dto.response;

import com.taskmanager.entity.Task.TaskPriority;
import com.taskmanager.entity.Task.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ====================================================
 * TaskResponse DTO
 * ====================================================
 *
 * What we send back to the frontend when returning task data.
 * This separates our API contract from our database schema.
 *
 * KEY DESIGN DECISION:
 * We include ownerName (from the User relationship) without
 * including the full User object. This prevents:
 * 1. Over-fetching (sending too much data)
 * 2. Circular references (Task → User → Tasks → User...)
 * 3. Security issues (exposing password hash in response)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // From the User relationship — just the name, not the full user object
    private Long userId;
    private String ownerName;

    /**
     * Convenience field computed from status.
     * True if status == COMPLETED.
     * We could compute this on the frontend, but it's nice to have server-side.
     */
    private boolean completed;
}

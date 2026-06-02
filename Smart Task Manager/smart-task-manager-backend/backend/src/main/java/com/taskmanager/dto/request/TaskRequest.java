package com.taskmanager.dto.request;

import com.taskmanager.entity.Task.TaskPriority;
import com.taskmanager.entity.Task.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * ====================================================
 * TaskRequest DTO
 * ====================================================
 *
 * Used for both CREATE and UPDATE task operations.
 * On create: title is required (validated).
 * On update: any field can be sent (partial updates handled in service).
 *
 * Notice: We don't include 'userId' here!
 * The user is identified from the JWT token, not from the request body.
 * This prevents users from creating tasks for other users.
 */
@Data
public class TaskRequest {

    @NotBlank(message = "Task title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    /**
     * Status is optional in request.
     * If null, defaults to PENDING (set in entity).
     * Valid values: "PENDING", "IN_PROGRESS", "COMPLETED"
     */
    private TaskStatus status;

    /**
     * Priority is optional in request.
     * If null, defaults to MEDIUM (set in entity).
     * Valid values: "LOW", "MEDIUM", "HIGH"
     */
    private TaskPriority priority;

    /**
     * Due date is optional.
     * Format in JSON: "2024-12-31" (ISO 8601 date format)
     * Jackson automatically converts string to LocalDate.
     */
    private LocalDate dueDate;
}

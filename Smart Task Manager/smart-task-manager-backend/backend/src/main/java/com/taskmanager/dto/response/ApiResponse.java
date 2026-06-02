package com.taskmanager.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ====================================================
 * ApiResponse<T> - Generic Response Wrapper
 * ====================================================
 *
 * A consistent wrapper for ALL API responses.
 * This is a BEST PRACTICE for production APIs.
 *
 * WHY wrap responses?
 * ====================================================
 * Instead of:
 *   GET /api/tasks → [{ id: 1, title: "..." }]
 *
 * We return:
 *   GET /api/tasks → {
 *     success: true,
 *     message: "Tasks retrieved successfully",
 *     data: [{ id: 1, title: "..." }],
 *     timestamp: "2024-01-01T10:00:00"
 *   }
 *
 * Benefits:
 * 1. Consistent structure - frontend always knows what to expect
 * 2. Clear success/failure indicator
 * 3. Human-readable message for logging/debugging
 * 4. Timestamp for debugging and caching
 * 5. Wraps both single objects AND lists
 *
 * The <T> is a generic type parameter.
 * ApiResponse<TaskResponse> = response containing a TaskResponse
 * ApiResponse<List<TaskResponse>> = response containing a list of tasks
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;                   // Generic — can be anything

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    // ====================================================
    // STATIC FACTORY METHODS
    // ====================================================
    // These make it easy to create success/error responses.
    // Usage: return ApiResponse.success("Task created", task);

    /**
     * Creates a success response with data.
     * Example: ApiResponse.success("Task created", taskResponse)
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Creates a success response without data.
     * Example: ApiResponse.success("Task deleted") - no data needed
     */
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Creates an error response.
     * Example: ApiResponse.error("Task not found")
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}

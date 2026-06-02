package com.taskmanager.controller;

import com.taskmanager.dto.request.TaskRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.TaskResponse;
import com.taskmanager.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ====================================================
 * TaskController - Task CRUD Endpoints
 * ====================================================
 *
 * All endpoints here are PROTECTED (require JWT token).
 * Configured in SecurityConfig: .anyRequest().authenticated()
 *
 * @SecurityRequirement(name = "bearerAuth") = adds the
 * "lock" icon in Swagger UI so you can test with JWT.
 *
 * ====================================================
 * REST API CONVENTIONS:
 * ====================================================
 *
 * HTTP Methods and their meaning:
 * GET    = Read data (safe, idempotent)
 * POST   = Create new resource
 * PUT    = Replace entire resource
 * PATCH  = Partially update resource
 * DELETE = Remove resource
 *
 * HTTP Status Codes:
 * 200 OK         = Success with response body
 * 201 Created    = Resource was created
 * 204 No Content = Success with no response body (e.g. delete)
 * 400 Bad Request = Invalid request data
 * 401 Unauthorized = Not authenticated
 * 403 Forbidden   = Authenticated but not authorized
 * 404 Not Found   = Resource doesn't exist
 * 409 Conflict    = Resource conflict (e.g. duplicate email)
 * 500 Server Error = Something went wrong on the server
 */
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;

    /**
     * GET /api/tasks
     * GET /api/tasks?page=0&size=10&status=PENDING
     *
     * Get all tasks for the authenticated user (paginated).
     * Supports optional filtering by status.
     *
     * @RequestParam has defaultValue so these params are optional.
     */
    @GetMapping
    @Operation(summary = "Get all tasks",
               description = "Returns paginated list of tasks for the authenticated user")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {

        Page<TaskResponse> tasks = taskService.getAllTasks(page, size, status);

        return ResponseEntity.ok(
                ApiResponse.success("Tasks retrieved successfully", tasks)
        );
    }

    /**
     * POST /api/tasks
     *
     * Create a new task.
     * Returns 201 Created with the new task data.
     */
    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody TaskRequest request) {

        TaskResponse task = taskService.createTask(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created successfully", task));
    }

    /**
     * PUT /api/tasks/{id}
     *
     * Update an existing task.
     * {id} is a path variable — part of the URL.
     * Example: PUT /api/tasks/5 updates task with id=5
     *
     * @PathVariable extracts the id from the URL.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a task")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {

        TaskResponse task = taskService.updateTask(id, request);

        return ResponseEntity.ok(
                ApiResponse.success("Task updated successfully", task)
        );
    }

    /**
     * DELETE /api/tasks/{id}
     *
     * Delete a task. Returns 204 No Content (nothing to return).
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable Long id) {

        taskService.deleteTask(id);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success("Task deleted successfully"));
    }

    /**
     * GET /api/tasks/search?keyword=meeting&page=0&size=10
     *
     * Search tasks by keyword (searches title and description).
     */
    @GetMapping("/search")
    @Operation(summary = "Search tasks by keyword")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> searchTasks(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<TaskResponse> tasks = taskService.searchTasks(keyword, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("Search results", tasks)
        );
    }
}

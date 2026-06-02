package com.taskmanager.service;

import com.taskmanager.dto.request.TaskRequest;
import com.taskmanager.dto.response.TaskResponse;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.Task.TaskStatus;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.exception.UnauthorizedException;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ====================================================
 * TaskService - Task Management Business Logic
 * ====================================================
 *
 * Handles all task-related operations.
 * All methods first get the currently authenticated user
 * to ensure data isolation (users can only see their own tasks).
 *
 * ====================================================
 * SECURITY PRINCIPLE: Data Isolation
 * ====================================================
 *
 * Every task operation MUST verify the requesting user owns the task.
 * Without this check, a user could manipulate another user's tasks
 * by guessing task IDs.
 *
 * We always do:
 * 1. Find task by ID
 * 2. Check task.getUser().getId() == currentUser.getId()
 * 3. If not match → throw UnauthorizedException
 *
 * ====================================================
 * ENTITY → DTO CONVERSION (mapToTaskResponse)
 * ====================================================
 *
 * We NEVER return entities directly from controllers.
 * Always convert Entity → DTO to:
 * - Control exactly what data is exposed
 * - Prevent circular JSON serialization (User → Tasks → User...)
 * - Decouple API contract from DB schema
 */
@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    /**
     * ====================================================
     * Get All Tasks (with pagination and filtering)
     * ====================================================
     *
     * @param page   - Page number (0-indexed)
     * @param size   - Items per page
     * @param status - Optional status filter ("PENDING", "IN_PROGRESS", "COMPLETED")
     * @return Page<TaskResponse> with tasks and pagination metadata
     */
    @Transactional(readOnly = true)  // readOnly=true optimizes for read operations
    public Page<TaskResponse> getAllTasks(int page, int size, String status) {

        User currentUser = getCurrentUser();

        // Build Pageable: page 0, 10 items, sorted by createdAt descending (newest first)
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Task> tasks;

        if (status != null && !status.isEmpty()) {
            // Filter by status
            TaskStatus taskStatus = TaskStatus.valueOf(status.toUpperCase());
            tasks = taskRepository.findByUserAndStatus(currentUser, taskStatus, pageable);
        } else {
            // Get all tasks
            tasks = taskRepository.findByUser(currentUser, pageable);
        }

        // Convert each Task entity to TaskResponse DTO
        // Page.map() transforms page content while preserving pagination metadata
        return tasks.map(this::mapToTaskResponse);
    }

    /**
     * ====================================================
     * Create a New Task
     * ====================================================
     *
     * @param request - TaskRequest DTO with task details
     * @return The created task as TaskResponse
     */
    public TaskResponse createTask(TaskRequest request) {
        User currentUser = getCurrentUser();

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                // Use request value if provided, otherwise use entity defaults
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.PENDING)
                .priority(request.getPriority() != null ? request.getPriority() : Task.TaskPriority.MEDIUM)
                .dueDate(request.getDueDate())
                .user(currentUser)  // Associate task with current user
                .build();

        Task savedTask = taskRepository.save(task);
        return mapToTaskResponse(savedTask);
    }

    /**
     * ====================================================
     * Update an Existing Task
     * ====================================================
     *
     * @param taskId  - ID of the task to update
     * @param request - New task data
     * @return Updated task as TaskResponse
     */
    public TaskResponse updateTask(Long taskId, TaskRequest request) {
        User currentUser = getCurrentUser();

        // Find task (throws 404 if not found)
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        // Security check: ensure current user owns this task
        verifyTaskOwnership(task, currentUser);

        // Update only fields that are provided (partial update support)
        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());

        // @Transactional: changes are automatically saved when method returns
        // No explicit save() call needed for updates!
        Task updatedTask = taskRepository.save(task);
        return mapToTaskResponse(updatedTask);
    }

    /**
     * ====================================================
     * Delete a Task
     * ====================================================
     *
     * @param taskId - ID of the task to delete
     */
    public void deleteTask(Long taskId) {
        User currentUser = getCurrentUser();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        // Security check
        verifyTaskOwnership(task, currentUser);

        taskRepository.delete(task);
    }

    /**
     * ====================================================
     * Search Tasks
     * ====================================================
     *
     * @param keyword - Search term (searches title and description)
     * @param page    - Page number
     * @param size    - Items per page
     * @return Matching tasks (paginated)
     */
    @Transactional(readOnly = true)
    public Page<TaskResponse> searchTasks(String keyword, int page, int size) {
        User currentUser = getCurrentUser();

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Task> tasks = taskRepository.searchByKeyword(currentUser, keyword, pageable);

        return tasks.map(this::mapToTaskResponse);
    }

    // ====================================================
    // HELPER METHODS
    // ====================================================

    /**
     * Get the currently authenticated user.
     *
     * How it works:
     * 1. JwtAuthFilter has already validated the JWT and set authentication
     * 2. SecurityContextHolder stores the authentication for this request
     * 3. getPrincipal() returns our User object (which implements UserDetails)
     *
     * This is the bridge between Spring Security and our service layer.
     */
    private User getCurrentUser() {
        // Get the Principal (the authenticated user) from Spring Security context
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();  // getName() returns the username (email in our case)

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    /**
     * Verify the current user owns the task.
     * Prevents users from accessing/modifying other users' tasks.
     */
    private void verifyTaskOwnership(Task task, User currentUser) {
        if (!task.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to access this task");
        }
    }

    /**
     * Convert Task entity to TaskResponse DTO.
     *
     * This is the "mapping" or "transformation" step.
     * We manually copy fields and add computed fields like 'completed'.
     *
     * In larger projects, you'd use MapStruct library for this.
     * For clarity, we do it manually here.
     */
    private TaskResponse mapToTaskResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .userId(task.getUser().getId())
                .ownerName(task.getUser().getName())
                // Computed field: true if status is COMPLETED
                .completed(task.getStatus() == TaskStatus.COMPLETED)
                .build();
    }
}

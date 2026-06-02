package com.taskmanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ====================================================
 * Task Entity
 * ====================================================
 *
 * Maps to the 'tasks' table in MySQL.
 * Each task belongs to ONE user (many tasks → one user).
 *
 * ====================================================
 * ENUMS INSIDE THE CLASS:
 * ====================================================
 * We define TaskStatus and TaskPriority as enums inside this class.
 * Enums are stored as strings in the database (not numbers),
 * which makes the DB data readable and maintainable.
 *
 * EnumType.STRING = stores "PENDING" not "0"
 * EnumType.ORDINAL = stores 0,1,2... (BAD - breaks if enum order changes)
 *
 * ALWAYS use EnumType.STRING for enums in databases!
 */
@Entity
@Table(name = "tasks", indexes = {
    // Database indexes improve query performance for common lookups.
    // We index user_id since we'll often query "tasks WHERE user_id = ?"
    @Index(name = "idx_task_user_id", columnList = "user_id"),
    // Index on status since we'll filter "tasks WHERE status = ?"
    @Index(name = "idx_task_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    // ====================================================
    // ENUMS
    // ====================================================

    /**
     * Task Status Enum.
     * Represents the current state of a task in its lifecycle.
     * PENDING → IN_PROGRESS → COMPLETED
     */
    public enum TaskStatus {
        PENDING,        // Task created but not started
        IN_PROGRESS,    // Task currently being worked on
        COMPLETED       // Task is done
    }

    /**
     * Task Priority Enum.
     * Used to sort and organize tasks by importance.
     */
    public enum TaskPriority {
        LOW,    // Nice to have, not urgent
        MEDIUM, // Should be done soon
        HIGH    // Urgent, do first
    }

    // ====================================================
    // FIELDS
    // ====================================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    @NotBlank(message = "Task title is required")
    private String title;

    /**
     * Description is optional (nullable = true by default).
     * columnDefinition = TEXT allows long descriptions (up to 65,535 chars).
     * VARCHAR has a max of 255 chars which may not be enough.
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Status defaults to PENDING when a task is first created.
     * @Builder.Default is needed because @Builder ignores field initializers.
     * Without it, builder-created objects would have null status.
     */
    @Enumerated(EnumType.STRING)  // Stores as "PENDING", "IN_PROGRESS", "COMPLETED"
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TaskStatus status = TaskStatus.PENDING;

    /**
     * Priority defaults to MEDIUM.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private TaskPriority priority = TaskPriority.MEDIUM;

    /**
     * Due date is optional. LocalDate = just a date (no time component).
     * Stored as DATE in MySQL.
     */
    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ====================================================
    // RELATIONSHIP: Many Tasks → One User
    // ====================================================

    /**
     * Many-to-One Relationship.
     *
     * @ManyToOne:  Many tasks can belong to one user.
     * @JoinColumn: Creates a 'user_id' foreign key column in the tasks table.
     *              This is what links tasks to users in the database.
     *
     * fetch = EAGER: Load the user data WITH the task automatically.
     *   (OK here because we usually need to know task owner)
     *   LAZY would mean: only load user when explicitly called.
     *
     * WHY foreign key?
     *   tasks.user_id = users.id
     *   This is how relational databases link tables.
     *   If user_id = 5, this task belongs to the user with id = 5.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // ====================================================
    // LIFECYCLE CALLBACKS
    // ====================================================

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

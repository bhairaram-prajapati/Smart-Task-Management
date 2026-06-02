package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import com.taskmanager.entity.Task.TaskStatus;
import com.taskmanager.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * ====================================================
 * TaskRepository
 * ====================================================
 *
 * Handles all database operations for Task entities.
 * Demonstrates both:
 * 1. Spring Data method naming (auto-generated queries)
 * 2. @Query annotation (custom JPQL/SQL queries)
 *
 * ====================================================
 * PAGINATION with Pageable:
 * ====================================================
 *
 * Page<Task> findByUser(User user, Pageable pageable)
 *
 * Pageable contains: page number, page size, sort direction.
 * Page<Task> contains: the tasks + pagination metadata
 *   (total elements, total pages, current page, has next/prev).
 *
 * Usage: PageRequest.of(0, 10, Sort.by("createdAt").descending())
 *   → Get page 0, 10 items per page, newest first
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Get all tasks for a specific user (paginated).
     * Auto-generated SQL: SELECT * FROM tasks WHERE user_id = ? LIMIT ? OFFSET ?
     */
    Page<Task> findByUser(User user, Pageable pageable);

    /**
     * Get tasks filtered by user AND status (paginated).
     * Auto-generated SQL: SELECT * FROM tasks WHERE user_id = ? AND status = ?
     */
    Page<Task> findByUserAndStatus(User user, TaskStatus status, Pageable pageable);

    /**
     * ====================================================
     * Custom JPQL Query with @Query
     * ====================================================
     *
     * JPQL = Java Persistence Query Language.
     * Like SQL but uses entity class/field names, not table/column names.
     *
     * This query searches tasks by title OR description.
     * LOWER() makes it case-insensitive.
     * LIKE '%keyword%' matches if keyword appears anywhere.
     *
     * @param user    - The user whose tasks to search
     * @param keyword - The search term
     * @param pageable - Pagination config
     *
     * Note: "t.user = :user" compares the full User object,
     * not just the ID. JPA is smart enough to compare by ID.
     */
    @Query("SELECT t FROM Task t WHERE t.user = :user " +
           "AND (LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Task> searchByKeyword(@Param("user") User user,
                                @Param("keyword") String keyword,
                                Pageable pageable);

    /**
     * Count tasks by status for a user.
     * Used for dashboard statistics.
     * Auto-generated SQL: SELECT COUNT(*) FROM tasks WHERE user_id = ? AND status = ?
     */
    long countByUserAndStatus(User user, TaskStatus status);

    /**
     * Count ALL tasks for a user.
     * Auto-generated SQL: SELECT COUNT(*) FROM tasks WHERE user_id = ?
     */
    long countByUser(User user);
}

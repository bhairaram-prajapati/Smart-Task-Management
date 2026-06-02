package com.taskmanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * ====================================================
 * User Entity
 * ====================================================
 *
 * An "entity" in JPA represents a database table.
 * Each instance of this class = one row in the 'users' table.
 *
 * This class also implements UserDetails (Spring Security interface)
 * which makes Spring Security aware of our user structure.
 *
 * ====================================================
 * KEY ANNOTATIONS EXPLAINED:
 * ====================================================
 *
 * @Entity        - Marks this class as a JPA entity (maps to DB table)
 * @Table         - Specifies the exact table name in the database
 * @Id            - Marks the primary key field
 * @GeneratedValue - Auto-generates the ID (we use IDENTITY = auto-increment)
 * @Column        - Customizes column mapping (name, nullable, unique, length)
 * @OneToMany     - Defines the relationship: one user → many tasks
 *
 * ====================================================
 * LOMBOK ANNOTATIONS:
 * ====================================================
 *
 * @Data           - Generates: getters, setters, toString, equals, hashCode
 * @Builder        - Enables builder pattern: User.builder().name("X").build()
 * @NoArgsConstructor - Generates empty constructor (required by JPA)
 * @AllArgsConstructor - Generates constructor with all fields
 *
 * ====================================================
 * WHY UserDetails?
 * ====================================================
 *
 * Spring Security needs to know: who is the user, what's their
 * password, are they active? UserDetails is the contract.
 * By implementing it, Spring Security can load and verify our users.
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    /**
     * Primary Key.
     * IDENTITY strategy = MySQL AUTO_INCREMENT.
     * Spring/Hibernate sets this automatically — never set it manually.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User's full name.
     * nullable=false → NOT NULL constraint in database.
     * length=100 → VARCHAR(100) in database.
     */
    @Column(nullable = false, length = 100)
    @NotBlank(message = "Name is required")
    private String name;

    /**
     * Email as unique login identifier.
     * unique=true → UNIQUE constraint (no duplicate emails).
     */
    @Column(nullable = false, unique = true, length = 150)
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    /**
     * BCrypt-hashed password.
     * We NEVER store plain text passwords.
     * BCrypt is a one-way hashing algorithm designed for passwords.
     * length=255 because BCrypt hashes are always 60 chars,
     * but we add buffer.
     */
    @Column(nullable = false, length = 255)
    private String password;

    /**
     * @CreationTimestamp would auto-set this, but we use
     * @PrePersist for full control.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * One-to-Many Relationship.
     *
     * mappedBy = "user" means: the 'user' field in Task entity
     * owns this relationship (has the foreign key column).
     *
     * cascade = ALL: if we delete a User, all their Tasks are deleted too.
     * orphanRemoval = true: if a Task is removed from this list, delete it from DB.
     * fetch = LAZY: DON'T load tasks automatically with user (performance!).
     *   Load tasks only when explicitly called: user.getTasks()
     *
     * JsonIgnore would prevent infinite recursion in JSON serialization,
     * but we use DTOs instead — cleaner approach.
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Task> tasks;

    // ====================================================
    // LIFECYCLE CALLBACKS
    // ====================================================

    /**
     * @PrePersist: Runs BEFORE the entity is saved to DB for the first time.
     * Sets createdAt and updatedAt timestamps automatically.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * @PreUpdate: Runs BEFORE the entity is updated in DB.
     * Updates the updatedAt timestamp automatically.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ====================================================
    // UserDetails INTERFACE METHODS
    // ====================================================
    // Spring Security calls these methods to check the user's status.
    // We use email as the username (unique identifier).

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // For now, no roles. Return empty list.
        // Later you could return: List.of(new SimpleGrantedAuthority("ROLE_USER"))
        return List.of();
    }

    @Override
    public String getUsername() {
        // Spring Security uses this as the "username" for login
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Account never expires
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Account never gets locked
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Credentials never expire
    }

    @Override
    public boolean isEnabled() {
        return true; // All accounts are active
    }
}

package com.taskmanager.repository;

import com.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ====================================================
 * UserRepository
 * ====================================================
 *
 * The Repository layer is responsible for database operations.
 * It's the ONLY layer that directly talks to the database.
 *
 * ====================================================
 * HOW SPRING DATA JPA MAGIC WORKS:
 * ====================================================
 *
 * By extending JpaRepository<User, Long>, we get these
 * methods FOR FREE (no implementation needed!):
 *
 * - save(user)          → INSERT or UPDATE
 * - findById(id)        → SELECT WHERE id = ?
 * - findAll()           → SELECT * FROM users
 * - delete(user)        → DELETE
 * - count()             → SELECT COUNT(*)
 * - existsById(id)      → SELECT EXISTS(...)
 * - And many more!
 *
 * JpaRepository<User, Long> means:
 * - User = the entity type
 * - Long = the type of the primary key (id is Long)
 *
 * ====================================================
 * METHOD NAMING CONVENTION (Spring Data Query Methods):
 * ====================================================
 *
 * Spring Data JPA reads method names and automatically
 * generates SQL queries! The naming follows this pattern:
 *
 * findBy[Field]([value])
 * → SELECT * FROM users WHERE field = value
 *
 * findBy[Field1]And[Field2]([v1], [v2])
 * → SELECT * FROM users WHERE field1 = v1 AND field2 = v2
 *
 * existsBy[Field]([value])
 * → SELECT EXISTS(SELECT 1 FROM users WHERE field = value)
 *
 * @Repository annotation:
 * - Marks this as a Spring bean (though JpaRepository implies this)
 * - Enables Spring's exception translation
 *   (converts SQL exceptions to Spring DataAccessExceptions)
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their email address.
     * Used during login to look up the user.
     *
     * Spring Data generates this SQL:
     * SELECT * FROM users WHERE email = ? LIMIT 1
     *
     * Returns Optional<User> because:
     * - The user might not exist (wrong email)
     * - Optional is better than returning null (forces null check)
     * - Usage: userRepo.findByEmail(email).orElseThrow(...)
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if an email is already registered.
     * Used during registration to prevent duplicate accounts.
     *
     * Spring Data generates:
     * SELECT COUNT(*) > 0 FROM users WHERE email = ?
     *
     * Returns boolean (true = exists, false = doesn't exist)
     */
    boolean existsByEmail(String email);
}

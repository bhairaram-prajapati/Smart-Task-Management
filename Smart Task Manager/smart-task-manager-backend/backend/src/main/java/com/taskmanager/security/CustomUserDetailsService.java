package com.taskmanager.security;

import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ====================================================
 * CustomUserDetailsService
 * ====================================================
 *
 * Spring Security uses this service to load user details
 * during authentication and token validation.
 *
 * ====================================================
 * HOW IT FITS IN THE FLOW:
 * ====================================================
 *
 * During Login:
 * AuthController → AuthenticationManager → CustomUserDetailsService
 *   → loads user from DB → AuthenticationManager validates password
 *
 * During JWT validation (every request):
 * JwtAuthFilter → CustomUserDetailsService
 *   → loads user from DB → JwtUtils validates token
 *
 * ====================================================
 * WHY @Transactional?
 * ====================================================
 *
 * Our User entity has a LAZY-loaded 'tasks' collection.
 * @Transactional keeps the database session open while
 * Spring Security accesses the user, preventing
 * "LazyInitializationException" errors.
 *
 * In practice, we don't load tasks during authentication,
 * but it's good practice for any @Service that reads data.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Load user by username (which in our case is the email).
     *
     * Called by Spring Security when it needs to verify credentials
     * or when JwtAuthFilter needs to verify a JWT token.
     *
     * @param email - The user's email (Spring Security calls the param "username")
     * @return UserDetails - our User entity implements this interface
     * @throws UsernameNotFoundException if user doesn't exist
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        /*
         * We use orElseThrow() instead of if (user == null) check.
         * This is the modern Java 8+ way to handle Optional.
         * If user not found, immediately throws the exception.
         * Spring Security catches this and returns a 401 Unauthorized.
         */
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new UsernameNotFoundException("User not found with email: " + email)
                );
    }
}

package com.taskmanager.service;

import com.taskmanager.dto.request.LoginRequest;
import com.taskmanager.dto.request.RegisterRequest;
import com.taskmanager.dto.response.AuthResponse;
import com.taskmanager.entity.User;
import com.taskmanager.exception.EmailAlreadyExistsException;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;


    public AuthResponse register(RegisterRequest request) {

        // STEP 1: Check for duplicate email
        // We throw a custom exception that our GlobalExceptionHandler will catch
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                "Email already registered: " + request.getEmail()
            );
        }

        // STEP 2: Build the User entity
        // Using the Builder pattern: User.builder().field(value).build()
        // This is more readable than a constructor with many parameters
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                // Hash the password! passwordEncoder.encode() uses BCrypt
                // "$2a$10$randomsalt..." is what gets stored in the database
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        // STEP 3: Save to database
        // Spring Data JPA's save() method generates: INSERT INTO users ...
        User savedUser = userRepository.save(user);

        // STEP 4: Generate JWT token
        // User implements UserDetails, so we pass it directly
        String token = jwtUtils.generateToken(savedUser);

        // STEP 5: Return response
        return AuthResponse.builder()
                .token(token)
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .createdAt(savedUser.getCreatedAt())
                .build();
    }

    /**
     * ====================================================
     * Login an Existing User
     * ====================================================
     *
     * Steps:
     * 1. Use Spring Security's AuthenticationManager to verify credentials
     *    - It loads the user from DB using our UserDetailsService
     *    - It compares the provided password with the BCrypt hash
     * 2. If invalid credentials → AuthenticationManager throws exception
     * 3. If valid → generate JWT token
     * 4. Return token + user info
     *
     * @param request - LoginRequest DTO with email and password
     * @return AuthResponse with JWT token and user info
     */
    public AuthResponse login(LoginRequest request) {

        /*
         * AuthenticationManager.authenticate() does TWO things:
         * 1. Loads the user from DB by email (via UserDetailsService)
         * 2. Compares passwords using BCrypt
         *
         * If email doesn't exist → throws UsernameNotFoundException
         * If password is wrong   → throws BadCredentialsException
         * Our GlobalExceptionHandler converts these to 401 responses.
         *
         * UsernamePasswordAuthenticationToken is the "token" passed
         * to the AuthenticationManager. It's just a container for
         * the credentials we want to verify.
         */
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(),     // "username" (we use email)
                request.getPassword()   // Plain text password
            )
        );

        // getPrincipal() returns the authenticated UserDetails (our User object)
        User user = (User) authentication.getPrincipal();

        // Generate JWT token
        String token = jwtUtils.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .build();
    }
}

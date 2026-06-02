package com.taskmanager.exception;

import com.taskmanager.dto.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * ====================================================
 * GlobalExceptionHandler - Centralized Error Handling
 * ====================================================
 *
 * Instead of handling exceptions in every controller,
 * we centralize all exception handling here.
 *
 * ====================================================
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody
 * ====================================================
 * - @ControllerAdvice: intercepts exceptions from ALL controllers
 * - @ResponseBody: automatically serializes responses to JSON
 *
 * ====================================================
 * @ExceptionHandler(SomeException.class)
 * ====================================================
 * - Catches a specific exception type thrown ANYWHERE in the app
 * - The method returns the HTTP response to send to the client
 *
 * ====================================================
 * WITHOUT THIS CLASS:
 * ====================================================
 * Spring would return ugly HTML error pages (Whitelabel Error Page)
 * with stack traces — terrible for APIs!
 *
 * WITH THIS CLASS:
 * Clean JSON responses like:
 * {
 *   "success": false,
 *   "message": "Task not found with id: 5",
 *   "timestamp": "2024-01-01T10:00:00"
 * }
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handle ResourceNotFoundException → 404 Not Found
     * Thrown when: task not found, user not found
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(
            ResourceNotFoundException ex) {

        log.warn("Resource not found: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Handle EmailAlreadyExistsException → 409 Conflict
     * Thrown when: registering with an existing email
     */
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<Void>> handleEmailAlreadyExists(
            EmailAlreadyExistsException ex) {

        log.warn("Email conflict: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Handle UnauthorizedException → 403 Forbidden
     * Thrown when: accessing another user's resources
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(
            UnauthorizedException ex) {

        log.warn("Unauthorized access: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Handle BadCredentialsException → 401 Unauthorized
     * Thrown by Spring Security when: wrong email/password during login
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(
            BadCredentialsException ex) {

        log.warn("Authentication failed: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Invalid email or password"));
    }

    /**
     * Handle UsernameNotFoundException → 401 Unauthorized
     * Thrown by Spring Security when: user email not found during login
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleUsernameNotFound(
            UsernameNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Invalid email or password"));
    }

    /**
     * Handle MethodArgumentNotValidException → 400 Bad Request
     *
     * This is thrown when @Valid fails on a @RequestBody.
     * For example: empty title, invalid email format.
     *
     * We extract ALL field errors and return them as a map:
     * {
     *   "title": "Task title is required",
     *   "email": "Invalid email format"
     * }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        // Extract each field error: field name → error message
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("Validation failed: {}", errors);

        ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Validation failed")
                .data(errors)  // Include the field errors in the 'data' field
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    /**
     * Handle IllegalArgumentException → 400 Bad Request
     * Thrown when: invalid enum value (e.g., status="INVALID")
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(
            IllegalArgumentException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Invalid value: " + ex.getMessage()));
    }

    /**
     * Handle all other unhandled exceptions → 500 Internal Server Error
     *
     * This is the "catch-all" handler.
     * Always log the full stack trace for server errors.
     * Return a generic message (don't expose internal details to clients!).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        // Log the full exception for debugging
        log.error("Unexpected error occurred: ", ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred. Please try again."));
    }
}

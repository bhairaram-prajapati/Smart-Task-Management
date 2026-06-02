package com.taskmanager.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ====================================================
 * AuthResponse DTO
 * ====================================================
 *
 * Returned after successful login or registration.
 * Contains the JWT token and basic user info.
 *
 * WHY return user info with the token?
 * The frontend needs to display the user's name immediately
 * after login — without this, they'd need to make another
 * API call just to get the user's name.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    /**
     * The JWT token string.
     * Frontend stores this in localStorage and sends it
     * in every subsequent request: "Authorization: Bearer <token>"
     */
    private String token;

    /**
     * Token type is always "Bearer" for JWT.
     * "Bearer" means "the bearer of this token is authenticated".
     * It's part of the OAuth 2.0 specification.
     */
    @Builder.Default
    private String tokenType = "Bearer";

    private Long id;
    private String name;
    private String email;
    private LocalDateTime createdAt;
}

package com.taskmanager.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * ====================================================
 * JwtAuthFilter - The Security Gatekeeper
 * ====================================================
 *
 * This filter runs on EVERY HTTP request before it reaches a controller.
 * It intercepts requests, checks for JWT tokens, and sets up authentication.
 *
 * OncePerRequestFilter = guaranteed to run exactly once per request
 * (not twice, which can happen with some servlet filters).
 *
 * ====================================================
 * HOW THE FILTER WORKS (step by step):
 * ====================================================
 *
 * Request comes in → Filter runs:
 *
 * 1. Extract "Authorization" header from request
 *    → "Bearer eyJhbGciOiJIUzI1NiJ9..."
 *
 * 2. Extract JWT token (remove "Bearer " prefix)
 *    → "eyJhbGciOiJIUzI1NiJ9..."
 *
 * 3. Extract username (email) from token payload
 *    → "user@example.com"
 *
 * 4. Load user from database by email
 *    → Gets full User object with roles, status etc.
 *
 * 5. Validate token (correct user? not expired? signature OK?)
 *    → true/false
 *
 * 6. If valid: SET authentication in SecurityContext
 *    → Spring Security now knows who this request is from
 *
 * 7. Pass request along to next filter/controller
 *
 * ====================================================
 * WHAT IS SecurityContextHolder?
 * ====================================================
 *
 * Think of it as a thread-local storage box.
 * It holds the currently authenticated user FOR THIS REQUEST.
 *
 * After we set authentication here, ANY code can do:
 *   SecurityContextHolder.getContext().getAuthentication()
 * to get the current user — including our controllers!
 *
 * @RequiredArgsConstructor - Lombok generates constructor for final fields
 * (replaces @Autowired on constructor)
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    /**
     * This method is called for EVERY incoming HTTP request.
     *
     * @param request     - The incoming HTTP request
     * @param response    - The outgoing HTTP response (we can write errors here)
     * @param filterChain - The chain of filters; we call chain.doFilter() to continue
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try {
            // STEP 1: Extract JWT from the "Authorization" header
            String jwt = parseJwt(request);

            // STEP 2: If no token found, skip authentication (public endpoints)
            if (jwt == null) {
                filterChain.doFilter(request, response);
                return;
            }

            // STEP 3: Extract username from token
            String email = jwtUtils.extractUsername(jwt);

            // STEP 4: Only proceed if we have a username AND user isn't already authenticated
            // (getAuthentication() == null means not yet authenticated this request)
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // STEP 5: Load user from database
                // This validates the user still exists and is active
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(email);

                // STEP 6: Validate the token
                if (jwtUtils.isTokenValid(jwt, userDetails)) {

                    // STEP 7: Create authentication token
                    // This is Spring Security's representation of "authenticated user"
                    // Parameters: principal (user), credentials (null for JWT), authorities (roles)
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,                       // Credentials (null because JWT is enough)
                                    userDetails.getAuthorities() // Roles/permissions
                            );

                    // Add request details (IP, session, etc.) to authentication
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // STEP 8: Set authentication in Spring Security context
                    // From this point, Spring Security knows who this request is from
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    log.debug("Authenticated user: {} for URI: {}", email, request.getRequestURI());
                }
            }

        } catch (Exception e) {
            // Token validation failed — just log and continue
            // The request will fail authorization at the controller level
            log.error("Cannot set user authentication: {}", e.getMessage());
        }

        // STEP 9: Continue to the next filter or the actual controller
        filterChain.doFilter(request, response);
    }

    /**
     * Extract the JWT token string from the HTTP request.
     *
     * Looks for: Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
     * Returns: eyJhbGciOiJIUzI1NiJ9...
     *
     * @return JWT token string, or null if not found
     */
    private String parseJwt(HttpServletRequest request) {
        // Get the "Authorization" header value
        String headerAuth = request.getHeader("Authorization");

        // Check it exists AND starts with "Bearer "
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            // Return everything AFTER "Bearer " (7 characters)
            return headerAuth.substring(7);
        }

        return null; // No valid token found
    }
}

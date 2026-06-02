package com.taskmanager.config;

import com.taskmanager.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * ====================================================
 * SecurityConfig - Spring Security Configuration
 * ====================================================
 *
 * This is the most important configuration class.
 * It defines:
 * - Which endpoints are PUBLIC (no auth needed)
 * - Which endpoints are PROTECTED (JWT required)
 * - How passwords are hashed
 * - How authentication works
 * - CORS policy (which frontend origins can call our API)
 * - Session policy (stateless = no server-side sessions)
 *
 * ====================================================
 * @Configuration - This class defines Spring beans
 * @EnableWebSecurity - Activates Spring Security
 * @EnableMethodSecurity - Enables @PreAuthorize on methods
 * ====================================================
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    /**
     * ====================================================
     * SecurityFilterChain Bean
     * ====================================================
     *
     * This is the MAIN security configuration.
     * It defines the rules for every HTTP request.
     *
     * @Bean - Spring manages this object as a bean
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // ====================================================
            // CSRF Protection
            // ====================================================
            // CSRF (Cross-Site Request Forgery) protection is built
            // for traditional web apps with session cookies.
            // We use JWT tokens (stored in localStorage, sent in headers),
            // so CSRF attacks don't apply. We disable it.
            .csrf(AbstractHttpConfigurer::disable)

            // ====================================================
            // CORS Configuration
            // ====================================================
            // Allow our React frontend to call our API.
            // Without this, browsers block cross-origin API calls.
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))


            // ====================================================
            // Authorization Rules
            // ====================================================
            .authorizeHttpRequests(authz -> authz
                // PUBLIC endpoints — no authentication needed
                .requestMatchers("/api/auth/**").permitAll()        // Login, Register
                .requestMatchers("/swagger-ui/**").permitAll()      // API Docs
                .requestMatchers("/api-docs/**").permitAll()        // OpenAPI spec
                .requestMatchers("/swagger-ui.html").permitAll()    // Swagger UI

                // ALL other endpoints require authentication (valid JWT)
                .anyRequest().authenticated()
            )

            // ====================================================
            // Session Management
            // ====================================================
            // STATELESS = no HTTP sessions, no session cookies.
            // Each request must carry its own JWT token.
            // This is a REST API best practice.
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // ====================================================
            // Authentication Provider
            // ====================================================
            // Tells Spring Security HOW to authenticate users.
            // Our DaoAuthenticationProvider uses our UserDetailsService
            // and BCrypt for password comparison.
            .authenticationProvider(authenticationProvider())

            // ====================================================
            // Add JWT Filter
            // ====================================================
            // Add our JwtAuthFilter BEFORE Spring's default
            // UsernamePasswordAuthenticationFilter.
            // This way, JWT validation happens first on every request.
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * ====================================================
     * AuthenticationProvider Bean
     * ====================================================
     *
     * DaoAuthenticationProvider:
     * - Uses our UserDetailsService to load users from DB
     * - Uses BCryptPasswordEncoder to verify passwords
     *
     * Flow:
     * 1. Load user by email: userDetailsService.loadUserByUsername(email)
     * 2. Compare passwords: encoder.matches(rawPassword, hashedPassword)
     * 3. If match → authenticated!
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * ====================================================
     * AuthenticationManager Bean
     * ====================================================
     *
     * Used in AuthService to manually trigger authentication.
     * We call authenticationManager.authenticate(token) during login.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * ====================================================
     * PasswordEncoder Bean
     * ====================================================
     *
     * BCryptPasswordEncoder:
     * - One-way hash algorithm designed for passwords
     * - Includes a random "salt" to prevent rainbow table attacks
     * - Slow by design (configurable work factor) to prevent brute force
     * - NEVER use MD5, SHA1, or plain SHA256 for passwords!
     *
     * Usage:
     *   Saving:    encoder.encode("myPassword") → "$2a$10$..."
     *   Checking:  encoder.matches("myPassword", "$2a$10$...") → true/false
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * ====================================================
     * CORS Configuration
     * ====================================================
     *
     * CORS = Cross-Origin Resource Sharing.
     * Browsers block requests from one origin (domain:port)
     * to another by default. This is a browser security feature.
     *
     * Our React app runs on localhost:5173.
     * Our API runs on localhost:8080.
     * These are DIFFERENT origins, so we need CORS configuration.
     *
     * This configuration tells browsers:
     * "Hey, requests from localhost:5173 are allowed to call our API."
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Which origins (domains) can call our API
        configuration.setAllowedOrigins(List.of(frontendUrl, "http://localhost:3000"));

        // Which HTTP methods are allowed
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        // Which headers the browser can send
        // "Authorization" is needed for our JWT tokens!
        configuration.setAllowedHeaders(List.of("*"));

        // Allow credentials (cookies, auth headers) to be sent
        configuration.setAllowCredentials(true);

        // Apply this CORS configuration to ALL endpoints
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}

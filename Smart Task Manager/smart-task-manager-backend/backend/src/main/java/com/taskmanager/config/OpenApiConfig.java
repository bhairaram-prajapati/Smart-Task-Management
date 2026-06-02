package com.taskmanager.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * ====================================================
 * OpenApiConfig - Swagger Documentation
 * ====================================================
 *
 * Configures automatic API documentation.
 * Access at: http://localhost:8080/swagger-ui.html
 *
 * @OpenAPIDefinition - Sets the overall API metadata
 * @SecurityScheme   - Defines "Bearer Auth" for Swagger UI
 *   so you can test protected endpoints by entering your JWT token.
 *
 * After login, copy the JWT token, click "Authorize" in Swagger UI,
 * paste "Bearer <your_token>" and all protected endpoints become accessible.
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Smart Task Manager API",
        version = "1.0.0",
        description = "A full-stack task management application with JWT authentication. " +
                      "Register a user, login to get a JWT token, then use the token to " +
                      "access protected endpoints.",
        contact = @Contact(
            name = "Smart Task Manager",
            email = "admin@taskmanager.com"
        )
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "Development Server")
    },
    security = @SecurityRequirement(name = "bearerAuth")  // Apply JWT auth to all endpoints by default
)
@SecurityScheme(
    name = "bearerAuth",
    description = "JWT token authentication. Get token from /api/auth/login endpoint.",
    scheme = "bearer",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    // No additional configuration needed — annotations do everything
}

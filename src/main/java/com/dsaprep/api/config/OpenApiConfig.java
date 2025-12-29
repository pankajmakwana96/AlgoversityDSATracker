package com.dsaprep.api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI (Swagger) Configuration
 * Provides API documentation accessible at /swagger-ui.html
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "DSA Prep API",
                version = "1.0.0",
                description = "REST API for DSA Interview Preparation Platform. " +
                        "Provides endpoints for authentication, questions, progress tracking, and more.",
                contact = @Contact(
                        name = "Pankaj Kumar Makwana",
                        email = "support@dsaprep.com"
                ),
                license = @License(
                        name = "MIT License",
                        url = "https://opensource.org/licenses/MIT"
                )
        ),
        servers = {
                @Server(
                        url = "http://localhost:8080",
                        description = "Development Server"
                ),
                @Server(
                        url = "https://api.dsaprep.com",
                        description = "Production Server"
                )
        },
        security = {
                @SecurityRequirement(name = "Bearer Authentication")
        }
)
@SecurityScheme(
        name = "Bearer Authentication",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer",
        in = SecuritySchemeIn.HEADER,
        description = "Enter JWT token obtained from login/register endpoints"
)
public class OpenApiConfig {
}

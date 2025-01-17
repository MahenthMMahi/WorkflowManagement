package com.puppa.tm.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
        info = @Info(
                contact = @Contact(
                        name = "Puppa",
                        email = "puppa@example.com"
                ),
                description = "API Documentation for workflow",
                title = "Workflow Specifications",
                version = "v1.01"
        ),
        servers = {
                @Server(
                        description = "Local environment",
                        url = "http://localhost:8080/"
                ),
                @Server(
                        description = "Development environment",
                        url = "http://localhost:8080/"
                )
        },
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}

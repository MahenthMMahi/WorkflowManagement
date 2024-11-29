package com.puppa.tm.config;


import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;


@OpenAPIDefinition(
        info = @Info(
                contact = @Contact(
                        name = "Puppa",
                        email = "puppa.com"
                ),
                description = "API Documentation for work flow",
                title = "Work flow Specifications",
                version = "v1.01"
        ),
        servers = {
                @Server(
                        description = "local environment",
                        url = "http:// http://localhost:8080/"
                ),
                @Server(
                        description = "development environment",
                        url = "http:// http://localhost:8080/"
                )
        }
)
public class OpenApiConfig {
}


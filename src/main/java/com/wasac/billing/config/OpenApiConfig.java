package com.wasac.billing.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("WASAC/REG Utility Billing System API")
                        .description(
                                "Utility billing system for WASAC and REG with JWT auth, customer and meter "
                                        + "management, meter readings, tariff configuration, bill generation, "
                                        + "payments, and automated notifications. "
                                        + "Use Authorize with: Bearer <token> from login or OTP verify.")
                        .version("1.0.0")
                        .contact(new Contact().name("Your Team").email("dev@example.com")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(
                                BEARER_SCHEME,
                                new SecurityScheme()
                                        .name(BEARER_SCHEME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT from POST /api/auth/login or POST /api/auth/otp/verify (LOGIN)")));
    }
}

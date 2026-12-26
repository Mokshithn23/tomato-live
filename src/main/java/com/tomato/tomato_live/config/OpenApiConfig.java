
package com.tomato.tomato_live.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME =
            "bearerAuth";


    @Bean
    public OpenAPI tomatoLiveOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("Tomato Live API")
                        .version("1.0.0")
                        .description(
                                """
                                Food delivery dispatch and
                                near-real-time rider tracking API.

                                Features:
                                - JWT authentication
                                - Idempotent order creation
                                - Payment webhook processing
                                - Asynchronous rider dispatch
                                - Rider capacity management
                                - GPS tracking and ETA
                                - Admin dashboard and management
                                """
                        ))

                .components(
                        new Components()
                                .addSecuritySchemes(
                                        SECURITY_SCHEME,
                                        new SecurityScheme()
                                                .type(
                                                        SecurityScheme.Type.HTTP
                                                )
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                )

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(SECURITY_SCHEME)
                );
    }
}

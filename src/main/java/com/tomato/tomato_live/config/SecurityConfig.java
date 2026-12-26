
package com.tomato.tomato_live.config;

import com.tomato.tomato_live.auth.security.JwtAccessDeniedHandler;
import com.tomato.tomato_live.auth.security.JwtAuthenticationEntryPoint;
import com.tomato.tomato_live.auth.service.CustomUserDetailsService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    @Value("${app.eval.enabled:false}")
    private boolean evalEnabled;

    @Bean
    public AuthenticationManager authenticationManager(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(
                        userDetailsService
                );

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");

        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .requestCache(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                authenticationEntryPoint
                        )
                        .accessDeniedHandler(
                                accessDeniedHandler
                        )
                )

                .authorizeHttpRequests(auth -> {

                    // Evaluation endpoint
                    if (evalEnabled) {
                        auth.requestMatchers(
                                HttpMethod.POST,
                                "/api/eval/actors"
                        ).permitAll();
                    }

                    auth.requestMatchers(
                            "/api/eval/**"
                    ).denyAll();

                    // Public endpoints
                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/auth/login",
                            "/api/payments/webhook"
                    ).permitAll();

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/actuator/health",
                            "/docs",
                            "/docs/**",
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs",
                            "/v3/api-docs/**",
                            "/v3/api-docs.yaml"
                    ).permitAll();

                    // Customer endpoints
                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/orders",
                            "/api/support/ask"
                    ).hasRole("CUSTOMER");

                    // Rider endpoints
                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/riders/*/location",
                            "/api/riders/*/offers/*/accept"
                    ).hasRole("RIDER");

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/riders/*/offers"
                    ).hasRole("RIDER");

                    // Live order tracking
                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/orders/*/track"
                    ).hasAnyRole("CUSTOMER", "ADMIN");

                    // Order status updates
                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/orders/*/status"
                    ).hasAnyRole(
                            "CUSTOMER",
                            "RESTAURANT",
                            "RIDER",
                            "ADMIN"
                    );

                    // Order details
                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/orders/*"
                    ).hasAnyRole(
                            "CUSTOMER",
                            "RESTAURANT",
                            "RIDER",
                            "ADMIN"
                    );

                    // Administrative endpoints
                    auth.requestMatchers(
                            "/api/admin/**"
                    ).hasRole("ADMIN");

                    // Deny unspecified endpoints
                    auth.anyRequest().denyAll();
                })

                .oauth2ResourceServer(oauth2 -> oauth2

                        .authenticationEntryPoint(
                                authenticationEntryPoint
                        )

                        .accessDeniedHandler(
                                accessDeniedHandler
                        )

                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                );

        return http.build();
    }
}

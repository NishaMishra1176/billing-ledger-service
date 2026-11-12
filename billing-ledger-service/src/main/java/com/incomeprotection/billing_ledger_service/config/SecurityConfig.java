package com.incomeprotection.billing_ledger_service.config;

import com.incomeprotection.billing_ledger_service.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {})
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // OpenAPI / Swagger UI endpoints
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        // Spring Boot Actuator endpoints
                        .requestMatchers("/actuator/**").permitAll()
                        // Public endpoints: view premium plans & calculate premium quote
                        .requestMatchers(HttpMethod.GET, "/api/v1/billing/plans/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/billing/premium/calculate").permitAll()
                        // Testing helper for demo signature in sandbox
                        .requestMatchers("/api/v1/payments/demo/**", "/api/v1/billing/payments/demo/**").permitAll()
                        // Business endpoints (subscriptions, payments, ledger) - require authenticated user / admin
                        // Subscriptions & payments allow authenticated user or admin
                        .requestMatchers(
                                "/api/v1/subscriptions/**",
                                "/api/v1/billing/subscriptions/**",
                                "/api/v1/payments/**",
                                "/api/v1/billing/payments/**",
                                "/api/v1/ledger/**",
                                "/api/v1/billing/ledger/**",
                                "/api/v1/billing/**"
                        ).permitAll() // permitted at filter level; fine-grained user isolation and @PreAuthorize handled in controllers/services
                        .anyRequest().authenticated()
                );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

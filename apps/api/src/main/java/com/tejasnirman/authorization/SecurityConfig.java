package com.tejasnirman.authorization;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.shared.ApiResponse;
import com.tejasnirman.shared.AuthRateLimitFilter;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CookieJwtAuthenticationFilter jwtFilter,
            AuthRateLimitFilter rateLimitFilter,
            ObjectMapper objectMapper,
            @Value("${tn.security.swagger-enabled:false}") boolean swaggerEnabled
    ) throws Exception {
        http
                .cors(cors -> {})
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers
                        .contentTypeOptions(Customizer.withDefaults())
                        .frameOptions(frame -> frame.deny())
                        .referrerPolicy(ref -> ref.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                        .permissionsPolicyHeader(perm -> perm.policy("camera=(), microphone=(), geolocation=()"))
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, authEx) -> {
                            res.setStatus(ErrorCode.AUTHENTICATION_REQUIRED.getStatus().value());
                            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            objectMapper.writeValue(
                                    res.getOutputStream(),
                                    ApiResponse.fail(ErrorCode.AUTHENTICATION_REQUIRED, "Authentication is required")
                            );
                        })
                        .accessDeniedHandler((req, res, deniedEx) -> {
                            res.setStatus(ErrorCode.PERMISSION_DENIED.getStatus().value());
                            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            objectMapper.writeValue(
                                    res.getOutputStream(),
                                    ApiResponse.fail(ErrorCode.PERMISSION_DENIED, "Access denied")
                            );
                        })
                )
                .authorizeHttpRequests(auth -> {
                        auth.requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/logout",
                                "/api/v1/auth/forgot-password",
                                "/api/v1/auth/reset-password",
                                "/api/v1/public/enquiries",
                                "/api/v1/marketplace/properties/*/enquiries",
                                "/api/v1/marketplace/emi-calculate",
                                "/api/v1/marketplace/loan-enquiries",
                                "/api/v1/services/*/enquiries",
                                "/api/v1/payments/webhook/**"
                        ).permitAll();
                        auth.requestMatchers(HttpMethod.GET,
                                "/api/v1/reference/cities",
                                "/api/v1/catalog/**",
                                "/api/v1/suppliers/approved",
                                "/api/v1/marketplace/**",
                                "/api/v1/services/**",
                                "/api/v1/boq/formulas",
                                "/api/v1/boq/material-consumption",
                                "/api/v1/boq/masonry-specs",
                                "/actuator/health"
                        ).permitAll();
                        if (swaggerEnabled) {
                            auth.requestMatchers(HttpMethod.GET,
                                    "/v3/api-docs/**",
                                    "/swagger-ui/**",
                                    "/swagger-ui.html"
                            ).permitAll();
                        } else {
                            auth.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").denyAll();
                        }
                        auth.anyRequest().authenticated();
                })
                .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${tn.security.cors-allowed-origins:http://localhost:3000}") String allowedOriginsRaw
    ) {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOriginsRaw.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
        config.setAllowedOriginPatterns(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}

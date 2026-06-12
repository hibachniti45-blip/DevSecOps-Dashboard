package com.example.devsecops;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // =========================
    // 1. NOTIFICATIONS (PUBLIC)
    // =========================
    @Bean
    @Order(1)
    public SecurityFilterChain notificationChain(HttpSecurity http) throws Exception {

        http
            .securityMatcher("/api/notifications/**")
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            );

        return http.build();
    }

    // =========================
    // 2. MAIN SECURITY CHAIN
    // =========================
    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // ===== PUBLIC ENDPOINTS =====
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/ws-devsecops/**").permitAll()

                .requestMatchers(
                        "/api/argocd/test-connection",
                        "/api/argocd/applications",
                        "/api/argocd/stats/global"
                ).permitAll()

                .requestMatchers(
                        "/api/projects/**",
                        "/api/sonar/**",
                        "/api/users/**",
                        "/api/security/**",
                        "/api/export/**",
                        "/api/admin/alerts/**"
                ).permitAll()
                
                .requestMatchers("/test-quality-gate").permitAll()

                
                .requestMatchers("/api/gitlab/**").permitAll()


                // ===== PROTECTED ENDPOINTS =====
                .requestMatchers(
                        "/api/argocd/stats/developer",
                        "/api/sonar/stats/developer",
                        "/api/projects/my-projects",
                        "/api/projects/my-manager-projects"
                ).authenticated()

                .anyRequest().authenticated()
            )

            // 🔥 IMPORTANT FIX JWT KEYCLOAK
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );

        return http.build();
    }

    // =========================
    // 3. JWT CONVERTER (IMPORTANT)
    // =========================
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        return new JwtAuthenticationConverter();
    }

    // =========================
    // 4. CORS CONFIG
    // =========================
    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}

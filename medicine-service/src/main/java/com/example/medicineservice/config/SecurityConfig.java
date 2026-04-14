package com.example.medicineservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Routes publiques existantes
                        .requestMatchers("/images/**").permitAll()
                        .requestMatchers("/actuator/**").permitAll()

                        // Routes pour la communication inter-services
                        .requestMatchers(HttpMethod.POST, "/api/v1/medicines/{id}/reduce-stock").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/medicines/{id}/increase-stock").permitAll()

                        // Autoriser GET en lecture seule
                        .requestMatchers(HttpMethod.GET, "/api/v1/medicines/**").permitAll()

                        // ========== MODIFIER CES LIGNES ==========
                        // Autoriser POST pour créer des médicaments
                        .requestMatchers(HttpMethod.POST, "/api/v1/medicines").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/medicines/with-photo").permitAll()

                        // ========== AJOUTER CES LIGNES POUR PUT ==========
                        // Autoriser PUT pour modifier des médicaments
                        .requestMatchers(HttpMethod.PUT, "/api/v1/medicines/**").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/v1/medicines/{id}/with-photo").permitAll()

                        // Autoriser PATCH pour les mises à jour partielles
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/medicines/**").permitAll()

                        // Autoriser DELETE pour supprimer des médicaments
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/medicines/**").permitAll()

                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
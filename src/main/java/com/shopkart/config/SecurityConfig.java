
package com.shopkart.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.shopkart.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // CORS Configuration
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                Arrays.asList("http://localhost:5173")
        );

        configuration.setAllowedMethods(
                Arrays.asList(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                Arrays.asList("*")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    // Spring Security Configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            // Enable CORS
            .cors(cors ->
                cors.configurationSource(corsConfigurationSource())
            )

            // Disable CSRF for REST APIs
            .csrf(csrf -> csrf.disable())

            // Stateless JWT authentication
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                )
            )

            // Authorization rules
            .authorizeHttpRequests(auth -> auth

                // Allow CORS preflight requests
                .requestMatchers(
                        HttpMethod.OPTIONS, "/**"
                ).permitAll()

                // Public authentication APIs
                .requestMatchers(
                        "/api/users/register",
                        "/api/users/login"
                ).permitAll()

                // Public product APIs
                .requestMatchers(
                        HttpMethod.GET, "/api/products/**"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.POST, "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.PUT, "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE, "/api/products/**"
                ).hasRole("ADMIN")

                // Public category GET API
                .requestMatchers(
                        HttpMethod.GET, "/api/categories/**"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.POST, "/api/categories/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.PUT, "/api/categories/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE, "/api/categories/**"
                ).hasRole("ADMIN")

                // Cart APIs require login
                .requestMatchers("/api/cart/**").authenticated()

                // Admin order APIs
                .requestMatchers(
                        "/api/orders/admin/**"
                ).hasRole("ADMIN")

                // All remaining APIs require authentication
                .anyRequest().authenticated()
            )

            // JWT Filter
            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}


package co.edu.uniminuto.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method
    .configuration.EnableMethodSecurity;

import org.springframework.security.config.annotation.web
    .builders.HttpSecurity;

import org.springframework.security.config.annotation.web
    .configuration.EnableWebSecurity;

import org.springframework.security.config.annotation.web
    .configurers.AbstractHttpConfigurer;

import org.springframework.security.config.http
    .SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt
    .BCryptPasswordEncoder;

import org.springframework.security.crypto.password
    .PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.authentication
    .UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtFilter) {

        this.jwtFilter = jwtFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)

            .cors(cors ->
                cors.configurationSource(
                    corsConfigurationSource()))

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS))

            .exceptionHandling(errors -> errors

                .authenticationEntryPoint(
                    (request, response, exception) -> {

                        response.setStatus(401);
                        response.setContentType(
                            "application/json;charset=UTF-8");

                        response.getWriter().write(
                            "{\"status\":401,"
                            + "\"message\":"
                            + "\"Autenticación requerida\"}"
                        );
                    })

                .accessDeniedHandler(
                    (request, response, exception) -> {

                        response.setStatus(403);
                        response.setContentType(
                            "application/json;charset=UTF-8");

                        response.getWriter().write(
                            "{\"status\":403,"
                            + "\"message\":"
                            + "\"Acceso denegado\"}"
                        );
                    })
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    HttpMethod.OPTIONS, "/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/forgot-password",
                    "/api/auth/reset-password",
                    "/api/companies"
                ).permitAll()

                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/companies",
                    "/api/collection-points",
                    "/api/materials",
                    "/api/rewards",
                    "/api/educational-content"
                ).permitAll()

                
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/companies/pending"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/companies/me"
                ).hasRole("COMPANY")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/companies/{id}",
                    "/api/companies/{id}/materials",
                    "/api/companies/material/{materialId}",
                    "/api/collection-points/nearby",
                    "/api/collection-points/{id}",
                    "/api/collection-points/company/{companyId}",
                    "/api/educational-content/material/{materialId}"
                ).permitAll()

                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Value("${app.cors.allowed-origins:http://localhost:4200}")
    private List<String> allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {


        CorsConfiguration config =
            new CorsConfiguration();

        config.setAllowedOrigins(allowedOrigins);

        config.setAllowedMethods(
            List.of(
                "GET", "POST", "PUT",
                "PATCH", "DELETE", "OPTIONS"
            ));

        config.setAllowedHeaders(
            List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Bean
    public org.springframework.boot.web.servlet
            .FilterRegistrationBean<JwtAuthenticationFilter>
            jwtFilterRegistration() {

        var registration =
            new org.springframework.boot.web.servlet
                .FilterRegistrationBean<>(jwtFilter);

        registration.setEnabled(false);

        return registration;
    }

}

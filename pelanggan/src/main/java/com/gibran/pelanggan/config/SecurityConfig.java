
package com.gibran.pelanggan.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .formLogin(form -> form.disable())

            .httpBasic(basic -> basic.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                // Monitoring Prometheus
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/info",
                    "/actuator/prometheus")
                .permitAll()

                // H2 Console
                .requestMatchers("/h2-console/**")
                .permitAll()

                // Endpoint internal Auth Service
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/pelanggan/internal/exists/**")
                .permitAll()

                // Menambahkan data pelanggan tanpa login
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/pelanggan")
                .permitAll()

                // Melihat seluruh pelanggan hanya ADMIN
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/pelanggan")
                .hasRole("ADMIN")

                // Melihat detail pelanggan
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/pelanggan/**")
                .hasAnyRole("ADMIN", "PELANGGAN")

                // Mengubah pelanggan hanya ADMIN
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/pelanggan/**")
                .hasRole("ADMIN")

                // Menghapus pelanggan hanya ADMIN
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/pelanggan/**")
                .hasRole("ADMIN")

                // Endpoint lainnya membutuhkan autentikasi
                .anyRequest().authenticated()
            )

            .headers(headers ->
                headers.frameOptions(frame ->
                    frame.sameOrigin()))

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

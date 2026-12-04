
package com.gibran.order.config;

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
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

                // Monitoring Prometheus
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/info",
                    "/actuator/prometheus")
                .permitAll()

                // Daftar order: ADMIN dan PELANGGAN
                .requestMatchers(
                    HttpMethod.GET, "/api/order")
                    .hasAnyRole("ADMIN", "PELANGGAN")

                // Detail order: ADMIN dan PELANGGAN
                .requestMatchers(
                    HttpMethod.GET, "/api/order/**")
                    .hasAnyRole("ADMIN", "PELANGGAN")

                // Membuat order: ADMIN dan PELANGGAN
                .requestMatchers(
                    HttpMethod.POST, "/api/order")
                    .hasAnyRole("ADMIN", "PELANGGAN")

                // Mengubah dan menghapus order: ADMIN saja
                .requestMatchers(
                    HttpMethod.PUT, "/api/order/**")
                    .hasRole("ADMIN")
                .requestMatchers(
                    HttpMethod.DELETE, "/api/order/**")
                    .hasRole("ADMIN")

                .anyRequest().authenticated()
            )
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

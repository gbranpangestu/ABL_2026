package com.gibran.produk.config;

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

                .requestMatchers(
                    "/actuator/health",
                    "/actuator/info",
                    "/actuator/prometheus"
                ).permitAll()

                // GET boleh diakses tanpa token
                .requestMatchers(HttpMethod.GET, "/api/produk")
                    .permitAll()
                .requestMatchers(HttpMethod.GET, "/api/produk/**")
                    .permitAll()

                // POST hanya ADMIN
                .requestMatchers(HttpMethod.POST, "/api/produk/**")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.POST, "/api/produk")
                    .hasRole("ADMIN")

                // PUT hanya ADMIN
                .requestMatchers(HttpMethod.PUT, "/api/produk/**")
                    .hasRole("ADMIN")

                // DELETE hanya ADMIN
                .requestMatchers(HttpMethod.DELETE, "/api/produk/**")
                    .hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}

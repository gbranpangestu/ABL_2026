package com.gibran.auth.config;

import java.io.IOException;
import java.util.List;

import com.gibran.auth.service.JwtService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        long startTime = System.nanoTime();

        try {
            String header = request.getHeader("Authorization");

            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);

                try {
                    Claims claims = jwtService.extractClaims(token);
                    String username = claims.getSubject();
                    String role = claims.get("role", String.class);

                    if (username != null && role != null
                            && SecurityContextHolder.getContext()
                                    .getAuthentication() == null) {

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        username,
                                        null,
                                        List.of(new SimpleGrantedAuthority(
                                                "ROLE_" + role)));

                        SecurityContextHolder.getContext()
                                .setAuthentication(authentication);
                    }

                } catch (JwtException | IllegalArgumentException e) {
                    SecurityContextHolder.clearContext();
                    response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write(
                            "{\"pesan\":\"Token tidak valid atau kedaluwarsa\"}");
                    return;
                }
            }

            filterChain.doFilter(request, response);

        } finally {
            long duration = (System.nanoTime() - startTime)
                    / 1_000_000;

            String accessLog = String.format(
                    "[ACCESS] method=%s uri=%s status=%d duration=%dms",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    duration
            );

            if (response.getStatus() >= 500) {
                logger.error(accessLog);
            } else if (response.getStatus() >= 400) {
                logger.warn(accessLog);
            } else {
                logger.info(accessLog);
            }
        }
    }
}

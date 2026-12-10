package com.gibran.order.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final SecretKey secretKey;

    public JwtAuthenticationFilter(
            @Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        long startTime = System.nanoTime();

        try {
            SecurityContextHolder.clearContext();

            String header = request.getHeader("Authorization");

            if (header != null && header.startsWith("Bearer ")) {
                try {
                    String token = header.substring(7).trim();

                    if (token.isEmpty()) {
                        response.sendError(
                                HttpServletResponse.SC_UNAUTHORIZED,
                                "Token tidak boleh kosong");
                        return;
                    }

                    Claims claims = Jwts.parser()
                            .verifyWith(secretKey)
                            .build()
                            .parseSignedClaims(token)
                            .getPayload();

                    String username = claims.getSubject();
                    String role = claims.get("role", String.class);

                    if (username == null || username.isBlank()
                            || role == null
                            || (!role.equals("ADMIN")
                                && !role.equals("PELANGGAN"))) {
                        response.sendError(
                                HttpServletResponse.SC_UNAUTHORIZED,
                                "Token tidak valid");
                        return;
                    }

                    if ("PELANGGAN".equals(role)) {
                        Object pelangganId = claims.get("pelangganId");

                        if (pelangganId == null) {
                            response.sendError(
                                    HttpServletResponse.SC_UNAUTHORIZED,
                                    "Token pelanggan tidak memiliki pelangganId");
                            return;
                        }

                        try {
                            long id = Long.parseLong(
                                    pelangganId.toString());

                            if (id <= 0) {
                                response.sendError(
                                        HttpServletResponse.SC_UNAUTHORIZED,
                                        "pelangganId tidak valid");
                                return;
                            }
                        } catch (NumberFormatException e) {
                            response.sendError(
                                    HttpServletResponse.SC_UNAUTHORIZED,
                                    "pelangganId tidak valid");
                            return;
                        }
                    }

                    var authentication =
                            new UsernamePasswordAuthenticationToken(
                                    claims,
                                    null,
                                    List.of(new SimpleGrantedAuthority(
                                            "ROLE_" + role)));

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);

                } catch (JwtException | IllegalArgumentException e) {
                    SecurityContextHolder.clearContext();

                    response.sendError(
                            HttpServletResponse.SC_UNAUTHORIZED,
                            "Token tidak valid atau kedaluwarsa");
                    return;
                }
            }

            filterChain.doFilter(request, response);

        } finally {
            long duration = (System.nanoTime() - startTime)
                    / 1_000_000;

            int status = response.getStatus();

            String accessLog = String.format(
                    "[ACCESS] method=%s uri=%s status=%d duration=%dms",
                    request.getMethod(),
                    request.getRequestURI(),
                    status,
                    duration
            );

            if (status >= 500) {
                logger.error(accessLog);
            } else if (status >= 400) {
                logger.warn(accessLog);
            } else {
                logger.info(accessLog);
            }
        }
    }
}


package com.gibran.order_query.config;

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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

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

        SecurityContextHolder.clearContext();

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = Jwts.parser()
                        .verifyWith(secretKey)
                        .build()
                        .parseSignedClaims(header.substring(7))
                        .getPayload();

                String username = claims.getSubject();
                String role = claims.get("role", String.class);

                if (username == null || username.isBlank()
                        || role == null
                        || (!role.equals("ADMIN")
                        && !role.equals("PELANGGAN"))) {
                    response.sendError(401, "Token tidak valid");
                    return;
                }

                if ("PELANGGAN".equals(role)) {
                    Object pelangganId = claims.get("pelangganId");

                    if (!(pelangganId instanceof Number)
                            || ((Number) pelangganId).longValue() <= 0) {
                        response.sendError(
                                401, "Token pelanggan tidak valid");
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
                        401, "Token tidak valid atau kedaluwarsa");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}

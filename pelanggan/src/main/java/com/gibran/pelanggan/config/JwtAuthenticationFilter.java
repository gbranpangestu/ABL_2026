
package com.gibran.pelanggan.config;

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

        // Request tanpa token diteruskan ke SecurityConfig.
        // Endpoint yang membutuhkan login akan ditolak di sana.
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {

            String token = header.substring(7);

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

            // Validasi khusus pelanggan.
            if ("PELANGGAN".equals(role)) {

                Object pelangganId = claims.get("pelangganId");

                if (!(pelangganId instanceof Number)
                        || ((Number) pelangganId).longValue() <= 0) {

                    response.sendError(
                            HttpServletResponse.SC_UNAUTHORIZED,
                            "Token pelanggan tidak valid");
                    return;
                }
            }

            // Debug JWT.
            System.out.println("========== JWT DEBUG ==========");
            System.out.println("Username: " + username);
            System.out.println("Role: " + role);
            System.out.println("Pelanggan ID: "
                    + claims.get("pelangganId"));
            System.out.println("Request URI: "
                    + request.getRequestURI());
            System.out.println("================================");

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            claims,
                            null,
                            List.of(
                                    new SimpleGrantedAuthority(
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

        filterChain.doFilter(request, response);
    }
}


package com.gibran.auth.controller;

import java.util.Map;

import com.gibran.auth.dto.LoginRequest;
import com.gibran.auth.dto.RegisterRequest;
import com.gibran.auth.entity.User;
import com.gibran.auth.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/test")
    public ResponseEntity<?> test() {
        return ResponseEntity.ok(Map.of(
                "service", "Auth Service",
                "pesan", "Auth Service berhasil diperbarui melalui Jenkins!",
                "status", "running"
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request) {
        try {
            User user = authService.registerPelanggan(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "pesan", "Registrasi berhasil",
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "role", user.getRole().getNama(),
                    "pelangganId", user.getPelangganId()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("pesan", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request) {
        try {
            String token = authService.login(
                    request.getUsername(),
                    request.getPassword());

            return ResponseEntity.ok(Map.of(
                    "pesan", "Login berhasil",
                    "token", token,
                    "tokenType", "Bearer"
            ));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("pesan", "Username atau password salah"));
        }
    }
}


package com.gibran.pelanggan.controller;

import java.util.List;

import io.jsonwebtoken.Claims;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.gibran.pelanggan.entity.Pelanggan;
import com.gibran.pelanggan.services.PelangganServices;
//
@RestController
@RequestMapping("/api/pelanggan")
public class PelangganController {

    @Autowired
    private PelangganServices pelangganServices;

    @Value("${internal.api.key}")
    private String internalApiKey;

    // Mengambil authentication dari JWT Filter
    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext()
                .getAuthentication();
    }

    // Memeriksa apakah pengguna adalah ADMIN
    private boolean isAdmin() {

        Authentication auth = getAuthentication();

        return auth != null
                && auth.isAuthenticated()
                && auth.getAuthorities().stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ROLE_ADMIN"));
    }

    // Mengambil pelangganId dari JWT
    private Long getPelangganIdFromToken() {

        Authentication auth = getAuthentication();

        if (auth == null
                || !auth.isAuthenticated()
                || !(auth.getPrincipal() instanceof Claims)) {
            return null;
        }

        Claims claims = (Claims) auth.getPrincipal();

        Object id = claims.get("pelangganId");

        if (!(id instanceof Number)) {
            return null;
        }

        long pelangganId = ((Number) id).longValue();

        return pelangganId > 0 ? pelangganId : null;
    }

    // Memeriksa hak akses pelanggan
    private boolean canAccessPelanggan(Long id) {

        if (isAdmin()) {
            return true;
        }

        Long tokenPelangganId = getPelangganIdFromToken();

        return tokenPelangganId != null
                && tokenPelangganId.equals(id);
    }

    // ==========================================
    // INTERNAL API
    // ==========================================

    @GetMapping("/internal/exists/{id}")
    public ResponseEntity<Boolean> checkPelangganExists(
            @PathVariable Long id,
            @RequestHeader(
                    value = "X-Internal-Api-Key",
                    required = false) String apiKey) {

        if (apiKey == null
                || !apiKey.equals(internalApiKey)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .build();
        }

        return ResponseEntity.ok(
                pelangganServices.existsById(id));
    }

    // ==========================================
    // GET ALL PELANGGAN - ADMIN ONLY
    // ==========================================

    @GetMapping
    public ResponseEntity<?> getAllPelanggan() {

        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Hanya ADMIN yang boleh melihat semua pelanggan");
        }

        List<Pelanggan> pelanggan =
                pelangganServices.getAllPelanggan();

        return ResponseEntity.ok(pelanggan);
    }

    // ==========================================
    // GET PELANGGAN BY ID
    // ADMIN: SEMUA DATA
    // PELANGGAN: HANYA DATA SENDIRI
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getPelangganById(
            @PathVariable Long id) {

        if (!canAccessPelanggan(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Anda tidak memiliki akses ke data pelanggan ini");
        }

        Pelanggan pelanggan =
                pelangganServices.getPelangganById(id);

        if (pelanggan == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(pelanggan);
    }

    // ==========================================
    // CREATE PELANGGAN - TANPA LOGIN
    // ==========================================

    @PostMapping
    public ResponseEntity<?> createPelanggan(
            @RequestBody Pelanggan pelanggan) {

        Pelanggan savedPelanggan =
                pelangganServices.savePelanggan(pelanggan);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedPelanggan);
    }

    // ==========================================
    // UPDATE PELANGGAN - ADMIN ONLY
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePelanggan(
            @PathVariable Long id,
            @RequestBody Pelanggan pelanggan) {

        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Hanya ADMIN yang boleh mengubah data pelanggan");
        }

        Pelanggan updatedPelanggan =
                pelangganServices.updatePelanggan(id, pelanggan);

        if (updatedPelanggan == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedPelanggan);
    }

    // ==========================================
    // DELETE PELANGGAN - ADMIN ONLY
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePelanggan(
            @PathVariable Long id) {

        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Hanya ADMIN yang boleh menghapus pelanggan");
        }

        Pelanggan pelanggan =
                pelangganServices.getPelangganById(id);

        if (pelanggan == null) {
            return ResponseEntity.notFound().build();
        }

        pelangganServices.deletePelanggan(id);

        return ResponseEntity.noContent().build();
    }
}

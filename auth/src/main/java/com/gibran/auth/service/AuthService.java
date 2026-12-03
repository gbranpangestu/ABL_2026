
package com.gibran.auth.service;

import com.gibran.auth.dto.RegisterRequest;
import com.gibran.auth.entity.Role;
import com.gibran.auth.entity.User;
import com.gibran.auth.repository.RoleRepository;
import com.gibran.auth.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RestClient restClient;
    private final String internalApiKey;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${services.pelanggan.url:http://localhost:8082}")
            String pelangganUrl,
            @Value("${internal.api.key}")
            String internalApiKey) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.restClient = RestClient.builder()
                .baseUrl(pelangganUrl)
                .build();
        this.internalApiKey = internalApiKey;
    }

    @Transactional
    public User registerPelanggan(RegisterRequest request) {

        if (request.getUsername() == null
                || request.getUsername().isBlank()) {
            throw new IllegalArgumentException(
                    "Username wajib diisi");
        }

        if (request.getPassword() == null
                || request.getPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "Password minimal 8 karakter");
        }

        if (request.getPelangganId() == null
                || request.getPelangganId() <= 0) {
            throw new IllegalArgumentException(
                    "ID pelanggan tidak valid");
        }

        String username = request.getUsername().trim();
        Long pelangganId = request.getPelangganId();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username sudah digunakan");
        }

        if (userRepository.existsByPelangganId(pelangganId)) {
            throw new IllegalArgumentException(
                    "ID pelanggan sudah memiliki akun");
        }

        Boolean pelangganExists;

        try {
            pelangganExists = restClient.get()
                    .uri("/api/pelanggan/internal/exists/{id}",
                            pelangganId)
                    .header("X-Internal-Api-Key", internalApiKey)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (requestHttp, responseHttp) -> {
                                throw new IllegalStateException(
                                        "Validasi ID pelanggan gagal. "
                                        + "Periksa konfigurasi API key "
                                        + "dan Pelanggan Service.");
                            })
                    .body(Boolean.class);

        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "Tidak dapat menghubungi Pelanggan Service. "
                    + "Pastikan service aktif di port 8082.",
                    e);
        }

        if (!Boolean.TRUE.equals(pelangganExists)) {
            throw new IllegalArgumentException(
                    "ID pelanggan tidak ditemukan");
        }

        Role role = roleRepository.findByNama("PELANGGAN")
                .orElseThrow(() -> new IllegalStateException(
                        "Role PELANGGAN belum tersedia"));

        User user = new User();
        user.setUsername(username);
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setPelangganId(pelangganId);

        return userRepository.save(user);
    }

    public String login(String username, String password) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new BadCredentialsException(
                    "Username atau password salah");
        }

        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new BadCredentialsException(
                        "Username atau password salah"));

        if (!passwordEncoder.matches(
                password, user.getPassword())) {
            throw new BadCredentialsException(
                    "Username atau password salah");
        }

        return jwtService.generateToken(
                user.getUsername(),
                user.getRole().getNama(),
                user.getPelangganId());
    }
}

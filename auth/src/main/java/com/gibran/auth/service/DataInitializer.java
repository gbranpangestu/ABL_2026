
package com.gibran.auth.service;

import com.gibran.auth.entity.Role;
import com.gibran.auth.entity.User;
import com.gibran.auth.repository.RoleRepository;
import com.gibran.auth.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:admin}") String adminUsername,
            @Value("${app.admin.password:Admin12345!}") String adminPassword) {

        return args -> {
            Role adminRole = roleRepository.findByNama("ADMIN")
                    .orElseGet(() -> roleRepository.save(new Role("ADMIN")));

            roleRepository.findByNama("PELANGGAN")
                    .orElseGet(() -> roleRepository.save(new Role("PELANGGAN")));

            if (!userRepository.existsByUsername(adminUsername)) {
                User admin = new User();
                admin.setUsername(adminUsername);
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRole(adminRole);
                admin.setPelangganId(null);

                userRepository.save(admin);
                System.out.println("Akun ADMIN berhasil dibuat.");
            }

            System.out.println("Role ADMIN dan PELANGGAN siap digunakan.");
        };
    }
}

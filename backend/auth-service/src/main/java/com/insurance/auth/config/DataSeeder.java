package com.insurance.auth.config;

import com.insurance.auth.entity.Role;
import com.insurance.auth.entity.User;
import com.insurance.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        for (int i = 1; i <= 5; i++) {
            String adminEmail = "admin" + i + "@insurance.com";
            if (userRepository.findByEmail(adminEmail).isEmpty()) {
                User admin = User.builder()
                        .name("Admin " + i)
                        .email(adminEmail)
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .build();
                userRepository.save(admin);
            }
        }
        System.out.println("Seeded/Verified 5 Admin accounts.");

        System.out.println("Current users in database:");
        userRepository.findAll().forEach(u -> System.out.println("Email: " + u.getEmail() + " | Role: " + u.getRole()));
    }
}

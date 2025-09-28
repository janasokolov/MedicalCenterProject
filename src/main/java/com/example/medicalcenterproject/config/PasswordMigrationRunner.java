package com.example.medicalcenterproject.config;

import com.example.medicalcenterproject.domain.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordMigrationRunner {

    @Bean
    CommandLineRunner migratePasswords(UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            userRepository.findAll().forEach(u -> {
                String p = u.getPassword();
                if (p != null && !p.startsWith("$2a$") && !p.startsWith("$2b$") && !p.startsWith("$2y$")) {
                    u.setPassword(encoder.encode(p));
                    userRepository.save(u);
                }
            });
        };
    }
}

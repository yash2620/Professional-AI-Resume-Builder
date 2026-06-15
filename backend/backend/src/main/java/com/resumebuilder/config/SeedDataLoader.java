package com.resumebuilder.config;

import com.resumebuilder.modules.auth.model.User;
import com.resumebuilder.modules.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SeedDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedDataLoader.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@local.dev")) {
            User admin = User.builder()
                    .email("admin@local.dev")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .name("Admin")
                    .build();
            userRepository.save(admin);
            log.info("Seeded default user: admin@local.dev / admin123");
        }
    }
}

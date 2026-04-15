package com.movie.user_service.config;

import com.movie.user_service.entity.User;
import com.movie.user_service.entity.UserRole;
import com.movie.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a default ADMIN account on first startup.
 *
 * This guarantees the system is usable right after deployment without
 * manually inserting rows into the database.
 *
 * Credentials are configured via application.yml (or env vars in Docker).
 * Change the defaults before production deployment!
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@moviereserve.com}")
    private String adminEmail;

    @Value("${app.admin.password:Admin@1234}")
    private String adminPassword;

    @Value("${app.admin.firstName:System}")
    private String adminFirstName;

    @Value("${app.admin.lastName:Admin}")
    private String adminLastName;

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(adminEmail)) {
            log.info("Admin account already exists — skipping seed");
            return;
        }

        User admin = User.builder()
                .firstName(adminFirstName)
                .lastName(adminLastName)
                .email(adminEmail)
                .phoneNumber("+1-000-000-0000")
                .password(passwordEncoder.encode(adminPassword))
                .role(UserRole.ADMIN)
                .isActive(true)
                .build();

        userRepository.save(admin);
        log.warn("=============================================================");
        log.warn("  Default ADMIN account created: {}", adminEmail);
        log.warn("  *** CHANGE THE DEFAULT PASSWORD IN PRODUCTION! ***");
        log.warn("=============================================================");
    }
}

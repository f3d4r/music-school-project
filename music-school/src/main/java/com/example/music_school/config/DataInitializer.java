package com.example.music_school.config;

import com.example.music_school.entities.Role;
import com.example.music_school.entities.User;
import com.example.music_school.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.default-email:admin@musicschool.com}")
    private String defaultAdminEmail;

    @Value("${app.admin.default-password:admin123}")
    private String defaultAdminPassword;

    @Value("${app.admin.default-first-name:Admin}")
    private String defaultAdminFirstName;

    @Value("${app.admin.default-last-name:System}")
    private String defaultAdminLastName;

    @Override
    public void run(String... args) {
        initializeDefaultAdmin();
    }

    private void initializeDefaultAdmin() {
        if (!userRepository.existsByRole(Role.ADMIN)) {
            log.info("Администраторов в системе не найдено. Создаём первого администратора...");

            User admin = new User();
            admin.setEmail(defaultAdminEmail);
            admin.setPassword(passwordEncoder.encode(defaultAdminPassword));
            admin.setFirstName(defaultAdminFirstName);
            admin.setLastName(defaultAdminLastName);
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);

            userRepository.save(admin);

            log.warn("СОЗДАН АДМИНИСТРАТОР ПО УМОЛЧАНИЮ");
            log.warn("Email: {}", defaultAdminEmail);
            log.warn("Пароль: {}", defaultAdminPassword);
        } else {
            log.info("В системе найдены администраторы. Создание по умолчанию не требуется.");
        }
    }
}

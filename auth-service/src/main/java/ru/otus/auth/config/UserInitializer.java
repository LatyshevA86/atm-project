package ru.otus.auth.config;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.otus.auth.enumerator.UserRole;
import ru.otus.auth.model.User;
import ru.otus.auth.repository.UserRepository;

import static ru.otus.auth.constants.DefaultUserConstants.ADMIN_PASSWORD;
import static ru.otus.auth.constants.DefaultUserConstants.ADMIN_USERNAME;
import static ru.otus.auth.constants.DefaultUserConstants.USER_PASSWORD;
import static ru.otus.auth.constants.DefaultUserConstants.USER_USERNAME;

@Component
@RequiredArgsConstructor
public class UserInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UserInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (!userRepository.existsByUsername(USER_USERNAME)) {
            User user = User.builder()
                    .username(USER_USERNAME)
                    .passwordHash(passwordEncoder.encode(USER_PASSWORD))
                    .enabled(true)
                    .role(UserRole.USER)
                    .build();
            userRepository.save(user);
            log.info("Created default user: user/password");
        }
        if (!userRepository.existsByUsername(ADMIN_USERNAME)) {
            User admin = User.builder()
                    .username(ADMIN_USERNAME)
                    .passwordHash(passwordEncoder.encode(ADMIN_PASSWORD))
                    .enabled(true)
                    .role(UserRole.ADMIN)
                    .build();
            userRepository.save(admin);
            log.info("Created default admin: admin/admin");
        }
    }
}

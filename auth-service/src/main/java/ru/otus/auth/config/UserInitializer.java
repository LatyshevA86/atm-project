package ru.otus.auth.config;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.otus.auth.model.User;
import ru.otus.auth.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class UserInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UserInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (!userRepository.existsByUsername("user")) {
            User user = User.builder()
                    .username("user")
                    .passwordHash(passwordEncoder.encode("password"))
                    .enabled(true)
                    .build();
            userRepository.save(user);
            log.info("Created default user: user/password");
        }
    }
}

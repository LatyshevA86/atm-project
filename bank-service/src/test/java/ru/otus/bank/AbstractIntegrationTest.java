package ru.otus.bank;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import ru.otus.bank.repository.AccountRepository;
import ru.otus.bank.service.AccountService;
import ru.otus.bank.service.TransactionEventService;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected AccountService accountService;

    @Autowired
    protected AccountRepository accountRepository;

    @Autowired
    protected TransactionEventService transactionEventService;

    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        log.info("PostgreSQL JDBC URL: {}", POSTGRES.getJdbcUrl());
        registry.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl() + "&currentSchema=bank");
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.schemas", () -> "bank");
        registry.add("spring.flyway.default-schema", () -> "bank");
        registry.add("app.kafka.enabled", () -> "false");
        registry.add("spring.task.scheduling.enabled", () -> "false");
    }

    @BeforeEach
    void resetHeldAmount() {
        accountRepository.findByUserId(1L).ifPresent(account -> {
            account.setHeldAmount(0);
            accountRepository.save(account);
        });
    }
}

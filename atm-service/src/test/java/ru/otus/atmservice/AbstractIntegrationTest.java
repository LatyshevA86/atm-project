package ru.otus.atmservice;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import ru.otus.atmservice.client.RoutingClient;
import ru.otus.atmservice.repository.AtmOperationRepository;
import ru.otus.atmservice.service.AtmBusinessService;
import ru.otus.atmservice.storage.JdbcCashStorage;
import ru.otus.atmservice.wiremock.WireMockRoutingUtils;

@Slf4j
@SpringBootTest
public abstract class AbstractIntegrationTest {

    @Autowired
    protected AtmBusinessService atmBusinessService;

    @Autowired
    protected JdbcCashStorage cashStorage;

    @Autowired
    protected AtmOperationRepository operationRepository;

    @Autowired
    protected RoutingClient routingClient;

    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17");

    protected static final WireMockServer ROUTING_SERVER =
            new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());

    static {
        POSTGRES.start();
        ROUTING_SERVER.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        log.info("PostgreSQL JDBC URL: {}", POSTGRES.getJdbcUrl());
        log.info("WireMock routing base URL: http://localhost:{}", ROUTING_SERVER.port());
        registry.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl() + "&currentSchema=atm");
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.schemas", () -> "atm");
        registry.add("spring.flyway.default-schema", () -> "atm");
        registry.add("app.integration.routing.base-url", () -> "http://localhost:" + ROUTING_SERVER.port());
        registry.add("app.retry.max-attempts", () -> "3");
        registry.add("app.retry.initial-interval", () -> "10ms");
        registry.add("app.retry.multiplier", () -> "2.0");
        registry.add("app.retry.max-interval", () -> "50ms");
        registry.add("app.kafka.enabled", () -> "false");
        registry.add("app.outbox.enabled", () -> "false");
        registry.add("app.outbox.poll-interval-ms", () -> "60000");
        registry.add("spring.task.scheduling.enabled", () -> "false");
    }

    @BeforeEach
    void resetRoutingWireMock() {
        WireMockRoutingUtils.reset(ROUTING_SERVER);
    }
}

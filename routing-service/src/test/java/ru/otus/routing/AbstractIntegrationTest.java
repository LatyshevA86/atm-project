package ru.otus.routing;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ru.otus.routing.client.BankClient;
import ru.otus.routing.wiremock.WireMockBankUtils;
import ru.otus.security.jwt.JwtService;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JwtService jwtService;

    @Autowired
    protected BankClient bankClient;

    protected static final WireMockServer BANK_SERVER =
            new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());

    static {
        BANK_SERVER.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        log.info("WireMock bank base URL: http://localhost:{}", BANK_SERVER.port());
        registry.add("app.integration.bank.base-url", () -> "http://localhost:" + BANK_SERVER.port());
        registry.add("app.retry.max-attempts", () -> "3");
        registry.add("app.retry.initial-interval", () -> "10ms");
        registry.add("app.retry.multiplier", () -> "2.0");
        registry.add("app.retry.max-interval", () -> "50ms");
    }

    @BeforeEach
    void resetAndStubBank() {
        WireMockBankUtils.reset(BANK_SERVER);
        WireMockBankUtils.stubDefaultProxyResponses(BANK_SERVER);
    }
}

package ru.otus.routing;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Set;

import ru.otus.security.AuthenticatedUser;
import ru.otus.security.constants.SecurityRole;
import ru.otus.security.jwt.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
class RoutingProxyTest {

    private static WireMockServer bankServer;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @BeforeAll
    static void startWireMock() {
        bankServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        bankServer.start();

        bankServer.stubFor(WireMock.get(urlEqualTo("/api/accounts/users/1"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":10,\"userId\":1,\"balance\":50000,\"currency\":\"RUB\"}")));

        bankServer.stubFor(WireMock.post(urlEqualTo("/api/accounts/10/debit"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"success\":true,\"balance\":45000,\"message\":\"Debit successful\"}")));
    }

    @AfterAll
    static void stopWireMock() {
        bankServer.stop();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.integration.bank.base-url", () -> "http://localhost:" + bankServer.port());
    }

    @Test
    void shouldRejectUnauthorizedRequest() throws Exception {
        mockMvc.perform(get("/api/accounts/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldProxyAccountRequest() throws Exception {
        mockMvc.perform(get("/api/accounts/me").header(HttpHeaders.AUTHORIZATION, bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(50000));
    }

    @Test
    void shouldProxyWithdrawRequest() throws Exception {
        mockMvc.perform(post("/api/operations/withdraw")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":10,\"amount\":5000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void shouldRejectAdminAccountRequest() throws Exception {
        mockMvc.perform(get("/api/accounts/me").header(HttpHeaders.AUTHORIZATION, adminBearerToken()))
                .andExpect(status().isForbidden());
    }

    private String bearerToken() {
        String token = jwtService.generateToken(AuthenticatedUser.builder()
                .id(1L)
                .username("user")
                .roles(Set.of(SecurityRole.USER.name()))
                .build());
        return "Bearer " + token;
    }

    private String adminBearerToken() {
        String token = jwtService.generateToken(AuthenticatedUser.builder()
                .id(2L)
                .username("admin")
                .roles(Set.of(SecurityRole.ADMIN.name()))
                .build());
        return "Bearer " + token;
    }
}

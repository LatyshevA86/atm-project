package ru.otus.routing;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import ru.otus.routing.constants.HttpHeaderConstants;
import ru.otus.routing.wiremock.WireMockBankUtils;
import ru.otus.security.AuthenticatedUser;
import ru.otus.security.constants.SecurityRole;

class RoutingProxyTest extends AbstractIntegrationTest {

    private static final String IDEMPOTENCY_KEY = "11111111-1111-1111-1111-111111111111";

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
                        .header(HttpHeaderConstants.IDEMPOTENCY_KEY, IDEMPOTENCY_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":10,\"amount\":5000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        WireMockBankUtils.verifyDebitWithIdempotencyKey(BANK_SERVER, 1, IDEMPOTENCY_KEY);
    }

    @Test
    void shouldPropagateBankIdempotencyConflictOnWithdraw() throws Exception {
        WireMockBankUtils.reset(BANK_SERVER);
        WireMockBankUtils.stubAccountByUserOk(BANK_SERVER);
        WireMockBankUtils.stubDebitStatus(BANK_SERVER, HttpStatus.CONFLICT.value());

        mockMvc.perform(post("/api/operations/withdraw")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .header(HttpHeaderConstants.IDEMPOTENCY_KEY, IDEMPOTENCY_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":10,\"amount\":5000}"))
                .andExpect(status().isConflict());

        WireMockBankUtils.verifyDebitWithIdempotencyKey(BANK_SERVER, 1, IDEMPOTENCY_KEY);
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

package ru.otus.atmservice.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestClientResponseException;
import ru.otus.atmservice.AbstractIntegrationTest;
import ru.otus.atmservice.security.JwtAuthenticationToken;
import ru.otus.atmservice.wiremock.WireMockRoutingUtils;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationResponse;
import ru.otus.security.AuthenticatedUser;
import ru.otus.security.constants.SecurityRole;

class RoutingClientRetryTest extends AbstractIntegrationTest {

    private static final String TEST_BEARER = "Bearer test-token";
    private static final String IDEMPOTENCY_KEY = "11111111-1111-1111-1111-111111111111";

    @BeforeEach
    void setSecurityContext() {
        AuthenticatedUser user = AuthenticatedUser.builder()
                .id(1L)
                .username("user")
                .roles(java.util.Set.of(SecurityRole.USER.name()))
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(
                user,
                "test-token",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getMyAccountShouldRetryOnServiceUnavailableAndSucceed() {
        WireMockRoutingUtils.stubAccountsMeRetryThenOk(ROUTING_SERVER);

        AccountDto account = routingClient.getMyAccount();

        assertThat(account.balance()).isEqualTo(50000);
        WireMockRoutingUtils.verifyAccountsMeWithBearer(ROUTING_SERVER, 3, TEST_BEARER);
    }

    @Test
    void getMyAccountShouldFailAfterMaxAttempts() {
        WireMockRoutingUtils.stubAccountsMeStatus(ROUTING_SERVER, HttpStatus.SERVICE_UNAVAILABLE.value());

        assertThatThrownBy(() -> routingClient.getMyAccount())
                .isInstanceOf(RestClientResponseException.class);

        WireMockRoutingUtils.verifyAccountsMe(ROUTING_SERVER, 3);
    }

    @Test
    void getMyAccountShouldNotRetryOnBadRequest() {
        WireMockRoutingUtils.stubAccountsMeStatus(ROUTING_SERVER, HttpStatus.BAD_REQUEST.value());

        assertThatThrownBy(() -> routingClient.getMyAccount())
                .isInstanceOf(RestClientResponseException.class);

        WireMockRoutingUtils.verifyAccountsMe(ROUTING_SERVER, 1);
    }

    @Test
    void depositShouldRetryOnServiceUnavailableAndSucceed() {
        WireMockRoutingUtils.stubDepositRetryThenOk(ROUTING_SERVER);

        OperationResponse response = routingClient.deposit(10L, 1000, IDEMPOTENCY_KEY);

        assertThat(response.success()).isTrue();
        assertThat(response.balance()).isEqualTo(51000);
        WireMockRoutingUtils.verifyDepositWithIdempotencyKey(ROUTING_SERVER, 3, IDEMPOTENCY_KEY);
    }

    @Test
    void depositShouldFailAfterMaxAttempts() {
        WireMockRoutingUtils.stubDepositStatus(ROUTING_SERVER, HttpStatus.SERVICE_UNAVAILABLE.value());

        assertThatThrownBy(() -> routingClient.deposit(10L, 1000, IDEMPOTENCY_KEY))
                .isInstanceOf(RestClientResponseException.class);

        WireMockRoutingUtils.verifyDepositWithIdempotencyKey(ROUTING_SERVER, 3, IDEMPOTENCY_KEY);
    }

    @Test
    void depositShouldNotRetryOnBadRequest() {
        WireMockRoutingUtils.stubDepositStatus(ROUTING_SERVER, HttpStatus.BAD_REQUEST.value());

        assertThatThrownBy(() -> routingClient.deposit(10L, 1000, IDEMPOTENCY_KEY))
                .isInstanceOf(RestClientResponseException.class);

        WireMockRoutingUtils.verifyDepositWithIdempotencyKey(ROUTING_SERVER, 1, IDEMPOTENCY_KEY);
    }
}

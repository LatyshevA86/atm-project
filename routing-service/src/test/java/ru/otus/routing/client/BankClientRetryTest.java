package ru.otus.routing.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientResponseException;
import ru.otus.common.dto.AccountDto;
import ru.otus.routing.AbstractIntegrationTest;
import ru.otus.routing.wiremock.WireMockBankUtils;

class BankClientRetryTest extends AbstractIntegrationTest {

    private static final String IDEMPOTENCY_KEY = "22222222-2222-2222-2222-222222222222";

    @Test
    void getAccountByUserShouldRetryOnServiceUnavailableAndSucceed() {
        WireMockBankUtils.stubAccountByUserRetryThenOk(BANK_SERVER);

        AccountDto account = bankClient.getAccountByUser(1L);

        assertThat(account.balance()).isEqualTo(50000);
        WireMockBankUtils.verifyAccountByUser(BANK_SERVER, 3);
    }

    @Test
    void getAccountByUserShouldFailAfterMaxAttempts() {
        WireMockBankUtils.stubAccountByUserStatus(BANK_SERVER, HttpStatus.SERVICE_UNAVAILABLE.value());

        assertThatThrownBy(() -> bankClient.getAccountByUser(1L))
                .isInstanceOf(RestClientResponseException.class);

        WireMockBankUtils.verifyAccountByUser(BANK_SERVER, 3);
    }

    @Test
    void getAccountByUserShouldNotRetryOnBadRequest() {
        WireMockBankUtils.stubAccountByUserStatus(BANK_SERVER, HttpStatus.BAD_REQUEST.value());

        assertThatThrownBy(() -> bankClient.getAccountByUser(1L))
                .isInstanceOf(RestClientResponseException.class);

        WireMockBankUtils.verifyAccountByUser(BANK_SERVER, 1);
    }

    @Test
    void creditShouldNotRetryOnServiceUnavailable() {
        WireMockBankUtils.stubCreditStatus(BANK_SERVER, HttpStatus.SERVICE_UNAVAILABLE.value());

        assertThatThrownBy(() -> bankClient.credit(10L, 1000, IDEMPOTENCY_KEY))
                .isInstanceOf(RestClientResponseException.class);

        WireMockBankUtils.verifyCreditWithIdempotencyKey(BANK_SERVER, 1, IDEMPOTENCY_KEY);
    }
}

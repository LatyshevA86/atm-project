package ru.otus.routing.client;

import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;
import ru.otus.routing.config.properties.ApplicationProperties;
import ru.otus.routing.config.properties.BankServiceProperties;

import java.net.URI;

import static ru.otus.routing.constants.HttpHeaderConstants.IDEMPOTENCY_KEY;

@Component
public class BankClient {

    private final RestClient bankRestClient;
    private final BankServiceProperties bankProperties;
    private final RetryTemplate retryTemplate;

    public BankClient(
            RestClient bankRestClient,
            ApplicationProperties applicationProperties,
            RetryTemplate retryTemplate) {
        this.bankRestClient = bankRestClient;
        this.bankProperties = applicationProperties.integration().bank();
        this.retryTemplate = retryTemplate;
    }

    public AccountDto getAccountByUser(Long userId) {
        return retryTemplate.execute(context -> bankRestClient
                .get()
                .uri(buildUri(bankProperties.accountByUserIdUrl(), userId))
                .retrieve()
                .body(AccountDto.class));
    }

    public OperationResponse debit(Long accountId, long amount, String idempotencyKey) {
        return retryTemplate.execute(context -> bankRestClient
                .post()
                .uri(buildUri(bankProperties.accountDebitUrl(), accountId))
                .header(IDEMPOTENCY_KEY, idempotencyKey)
                .body(OperationRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build())
                .retrieve()
                .body(OperationResponse.class));
    }

    public OperationResponse credit(Long accountId, long amount, String idempotencyKey) {
        return retryTemplate.execute(context -> bankRestClient
                .post()
                .uri(buildUri(bankProperties.accountCreditUrl(), accountId))
                .header(IDEMPOTENCY_KEY, idempotencyKey)
                .body(OperationRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build())
                .retrieve()
                .body(OperationResponse.class));
    }

    public AccountDto createAccount(Long userId) {
        return bankRestClient
                .post()
                .uri(buildUri(bankProperties.accountByUserIdUrl(), userId))
                .retrieve()
                .body(AccountDto.class);
    }

    private URI buildUri(String path, Object... values) {
        return UriComponentsBuilder.fromPath(path).buildAndExpand(values).toUri();
    }
}

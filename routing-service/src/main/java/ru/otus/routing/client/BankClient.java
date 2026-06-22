package ru.otus.routing.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;

@Component
public class BankClient {

    private final RestClient bankRestClient;

    public BankClient(@Qualifier("bankRestClient") RestClient bankRestClient) {
        this.bankRestClient = bankRestClient;
    }

    public AccountDto getAccountByUser(Long userId) {
        return bankRestClient
                .get()
                .uri("/api/accounts/by-user/{userId}", userId)
                .retrieve()
                .body(AccountDto.class);
    }

    public OperationResponse debit(Long accountId, long amount) {
        return bankRestClient
                .post()
                .uri("/api/accounts/{id}/debit", accountId)
                .body(OperationRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build())
                .retrieve()
                .body(OperationResponse.class);
    }

    public OperationResponse credit(Long accountId, long amount) {
        return bankRestClient
                .post()
                .uri("/api/accounts/{id}/credit", accountId)
                .body(OperationRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build())
                .retrieve()
                .body(OperationResponse.class);
    }

    public AccountDto createAccount(Long userId) {
        return bankRestClient
                .post()
                .uri("/api/accounts/by-user/{userId}", userId)
                .retrieve()
                .body(AccountDto.class);
    }
}

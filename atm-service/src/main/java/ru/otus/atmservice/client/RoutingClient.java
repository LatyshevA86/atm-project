package ru.otus.atmservice.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.otus.atmservice.security.JwtAuthenticationToken;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;

@Component
public class RoutingClient {

    private final RestClient routingRestClient;

    public RoutingClient(@Qualifier("routingRestClient") RestClient routingRestClient) {
        this.routingRestClient = routingRestClient;
    }

    public AccountDto getMyAccount() {
        return routingRestClient
                .get()
                .uri("/api/accounts/me")
                .header(HttpHeaders.AUTHORIZATION, currentBearerAuth())
                .retrieve()
                .body(AccountDto.class);
    }

    public OperationResponse withdraw(Long accountId, long amount) {
        return routingRestClient
                .post()
                .uri("/api/operations/withdraw")
                .header(HttpHeaders.AUTHORIZATION, currentBearerAuth())
                .body(OperationRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build())
                .retrieve()
                .body(OperationResponse.class);
    }

    public OperationResponse deposit(Long accountId, long amount) {
        return routingRestClient
                .post()
                .uri("/api/operations/deposit")
                .header(HttpHeaders.AUTHORIZATION, currentBearerAuth())
                .body(OperationRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build())
                .retrieve()
                .body(OperationResponse.class);
    }

    private String currentBearerAuth() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new IllegalStateException("Expected authenticated session with JWT");
        }
        Object credentials = jwtAuth.getCredentials();
        if (credentials == null) {
            throw new IllegalStateException("JWT is missing from security context");
        }
        return "Bearer " + credentials;
    }
}

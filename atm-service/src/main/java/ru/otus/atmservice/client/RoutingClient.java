package ru.otus.atmservice.client;

import org.springframework.http.HttpHeaders;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.otus.atmservice.config.properties.ApplicationProperties;
import ru.otus.atmservice.config.properties.RoutingServiceProperties;
import ru.otus.atmservice.security.JwtAuthenticationToken;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;

import static ru.otus.atmservice.constants.AuthConstants.BEARER_PREFIX;
import static ru.otus.atmservice.constants.HttpHeaderConstants.IDEMPOTENCY_KEY;

@Component
public class RoutingClient {

    private final RestClient routingRestClient;
    private final RoutingServiceProperties routingProperties;
    private final RetryTemplate retryTemplate;

    public RoutingClient(
            RestClient routingRestClient,
            ApplicationProperties properties,
            RetryTemplate retryTemplate) {
        this.routingRestClient = routingRestClient;
        this.routingProperties = properties.integration().routing();
        this.retryTemplate = retryTemplate;
    }

    public AccountDto getMyAccount() {
        return retryTemplate.execute(context -> routingRestClient
                .get()
                .uri(routingProperties.accountsMeUrl())
                .header(HttpHeaders.AUTHORIZATION, currentBearerAuth())
                .retrieve()
                .body(AccountDto.class));
    }

    public OperationResponse withdraw(Long accountId, long amount, String idempotencyKey) {
        return retryTemplate.execute(context -> routingRestClient
                .post()
                .uri(routingProperties.operationsWithdrawUrl())
                .header(HttpHeaders.AUTHORIZATION, currentBearerAuth())
                .header(IDEMPOTENCY_KEY, idempotencyKey)
                .body(OperationRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build())
                .retrieve()
                .body(OperationResponse.class));
    }

    public OperationResponse deposit(Long accountId, long amount, String idempotencyKey) {
        return retryTemplate.execute(context -> routingRestClient
                .post()
                .uri(routingProperties.operationsDepositUrl())
                .header(HttpHeaders.AUTHORIZATION, currentBearerAuth())
                .header(IDEMPOTENCY_KEY, idempotencyKey)
                .body(OperationRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build())
                .retrieve()
                .body(OperationResponse.class));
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
        return BEARER_PREFIX + credentials;
    }
}

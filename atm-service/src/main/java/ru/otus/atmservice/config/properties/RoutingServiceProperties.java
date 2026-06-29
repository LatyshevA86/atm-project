package ru.otus.atmservice.config.properties;

import jakarta.validation.constraints.NotBlank;

public record RoutingServiceProperties(

    @NotBlank
    String baseUrl,

    @NotBlank
    String accountsMeUrl,

    @NotBlank
    String operationsWithdrawUrl,

    @NotBlank
    String operationsDepositUrl
) {
}

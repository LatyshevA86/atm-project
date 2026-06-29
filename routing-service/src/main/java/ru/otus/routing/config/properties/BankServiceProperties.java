package ru.otus.routing.config.properties;

import jakarta.validation.constraints.NotBlank;

public record BankServiceProperties(

    @NotBlank
    String baseUrl,

    @NotBlank
    String accountByUserIdUrl,

    @NotBlank
    String accountDebitUrl,

    @NotBlank
    String accountCreditUrl,

    @NotBlank
    String internalToken
) {
}

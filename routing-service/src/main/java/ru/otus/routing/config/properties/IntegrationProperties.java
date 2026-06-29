package ru.otus.routing.config.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record IntegrationProperties(

    @Valid
    @NotNull
    BankServiceProperties bank
) {
}

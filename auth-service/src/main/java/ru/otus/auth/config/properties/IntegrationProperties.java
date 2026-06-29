package ru.otus.auth.config.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record IntegrationProperties(

    @Valid
    @NotNull
    AtmServiceProperties atm
) {
}

package ru.otus.atmservice.config.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record IntegrationProperties(

    @Valid
    @NotNull
    AuthServiceProperties auth,

    @Valid
    @NotNull
    RoutingServiceProperties routing
) {
}

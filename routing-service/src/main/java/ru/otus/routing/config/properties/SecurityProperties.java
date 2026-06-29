package ru.otus.routing.config.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record SecurityProperties(

    @Valid
    @NotNull
    JwtProperties jwt
) {
}

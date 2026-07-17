package ru.otus.atmservice.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Duration;

public record JwtProperties(

    @NotBlank
    String secret,

    @NotNull
    Duration accessTokenTtl // todo delete?
) {
}

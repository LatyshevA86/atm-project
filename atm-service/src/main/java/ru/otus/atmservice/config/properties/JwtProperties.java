package ru.otus.atmservice.config.properties;

import jakarta.validation.constraints.NotBlank;

public record JwtProperties(

    @NotBlank
    String secret
) {
}

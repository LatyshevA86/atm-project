package ru.otus.atmservice.config.properties;

import jakarta.validation.constraints.NotBlank;

public record AuthServiceProperties(

    @NotBlank
    String baseUrl,

    @NotBlank
    String tokenUrl
) {
}

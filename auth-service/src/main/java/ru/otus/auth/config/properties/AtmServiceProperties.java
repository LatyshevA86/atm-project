package ru.otus.auth.config.properties;

import jakarta.validation.constraints.NotBlank;

public record AtmServiceProperties(

    @NotBlank
    String baseUrl
) {
}

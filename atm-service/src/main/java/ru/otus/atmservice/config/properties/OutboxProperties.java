package ru.otus.atmservice.config.properties;

import jakarta.validation.constraints.Positive;

public record OutboxProperties(

    boolean enabled,

    @Positive
    long pollIntervalMs
) {
}

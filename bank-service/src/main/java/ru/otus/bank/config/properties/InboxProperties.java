package ru.otus.bank.config.properties;

import jakarta.validation.constraints.Positive;

public record InboxProperties(

    boolean enabled,

    @Positive
    long pollIntervalMs
) {
}

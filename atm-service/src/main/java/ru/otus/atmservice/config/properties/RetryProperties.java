package ru.otus.atmservice.config.properties;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

public record RetryProperties(

    @Min(1)
    int maxAttempts,

    @NotNull
    @DurationMin(nanos = 1)
    Duration initialInterval,

    @DecimalMin("1.0")
    double multiplier,

    @NotNull
    @DurationMin(nanos = 1)
    Duration maxInterval
) {
}

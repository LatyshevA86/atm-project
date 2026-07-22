package ru.otus.atmservice.config.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record ApplicationProperties(

    @Valid
    @NotNull
    SecurityProperties security,

    @Valid
    @NotNull
    IntegrationProperties integration,

    @Valid
    @NotNull
    RetryProperties retry,

    @Valid
    @NotNull
    OutboxProperties outbox,

    @Valid
    @NotNull
    KafkaProperties kafka
) {
}

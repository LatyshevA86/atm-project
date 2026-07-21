package ru.otus.bank.config.properties;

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
    KafkaProperties kafka,

    @Valid
    @NotNull
    InboxProperties inbox
) {
}

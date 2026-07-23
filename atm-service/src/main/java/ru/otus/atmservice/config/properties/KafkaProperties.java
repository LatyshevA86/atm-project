package ru.otus.atmservice.config.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Duration;

public record KafkaProperties(

    @NotBlank
    String bootstrapServers,

    @NotNull
    Boolean enabled,

    @Valid
    @NotNull
    KafkaConsumerProperties consumer,

    @Valid
    @NotNull
    KafkaProducerProperties producer,

    @Valid
    @NotNull
    KafkaSecurityProperties security,

    @Valid
    @NotNull
    KafkaTopicProperties topics
) {

    public record KafkaConsumerProperties(

        @NotBlank
        String autoOffsetReset,

        @NotNull
        Boolean enableAutoCommit,

        @NotBlank
        String groupId,

        @NotNull
        @Positive
        Integer badProcessingAttempts,

        @NotNull
        Duration badProcessingAttemptsTimeout
    ) {
    }

    public record KafkaProducerProperties(

        @NotNull
        Duration requestTimeout
    ) {
    }

    public record KafkaSecurityProperties(

        @NotBlank
        String protocol,

        String saslMechanism,

        String saslUsername,

        String saslPassword
    ) {
    }

    public record KafkaTopicProperties(

        @NotBlank
        String transactionConfirmedEvents,

        @NotBlank
        String transactionErrorsEvents
    ) {
    }
}

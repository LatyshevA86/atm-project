package ru.otus.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Событие ошибки подтверждения транзакции ATM")
public record TransactionErrorEvent(

    @Schema(description = "Идентификатор события", example = "550e8400-e29b-41d4-a716-446655440000")
    String eventId,

    @Schema(description = "Идентификатор транзакции", example = "1")
    Long transactionId,

    @Schema(description = "Идентификатор счёта", example = "1")
    Long accountId,

    @Schema(description = "Тип операции", example = "DEBIT")
    String type,

    @Schema(description = "Сумма в копейках", example = "5000")
    long amount,

    @Schema(description = "Время события", example = "2026-07-19T12:00:00Z")
    String occurredAt,

    @Schema(description = "Причина ошибки")
    String reason
) {
}

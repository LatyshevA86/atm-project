package ru.otus.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Транзакция по счёту")
public record TransactionDto(

    @Schema(description = "Идентификатор транзакции", example = "1")
    Long id,

    @Schema(description = "Идентификатор счёта", example = "1")
    Long accountId,

    @Schema(description = "Тип операции", example = "DEBIT")
    String type,

    @Schema(description = "Сумма в копейках", example = "5000")
    long amount,

    @Schema(description = "Статус транзакции", example = "PENDING_CONFIRMATION")
    String status,

    @Schema(description = "Дата и время создания", example = "2026-06-29T12:00:00")
    String createdAt
) {
}

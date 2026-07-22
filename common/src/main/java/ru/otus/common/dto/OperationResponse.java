package ru.otus.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Результат банковской операции")
public record OperationResponse(

    @Schema(description = "Успешность операции", example = "true")
    boolean success,

    @Schema(description = "Баланс после операции в рублях", example = "95000")
    long balance,

    @Schema(description = "Сообщение о результате")
    String message,

    @Schema(description = "Идентификатор транзакции", example = "1")
    Long transactionId,

    @Schema(description = "Статус транзакции", example = "PENDING_CONFIRMATION")
    String status
) {
}

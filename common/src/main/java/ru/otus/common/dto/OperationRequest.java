package ru.otus.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Запрос на банковскую операцию")
public record OperationRequest(

    @Schema(description = "Идентификатор счёта", example = "1")
    Long accountId,

    @Schema(description = "Сумма в рублях", example = "5000")
    long amount
) {
}

package ru.otus.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Банковский счёт")
public record AccountDto(

    @Schema(description = "Идентификатор счёта", example = "1")
    Long id,

    @Schema(description = "Идентификатор владельца", example = "1")
    Long userId,

    @Schema(description = "Баланс в рублях", example = "100000")
    long balance,

    @Schema(description = "Валюта", example = "RUB")
    String currency
) {
}

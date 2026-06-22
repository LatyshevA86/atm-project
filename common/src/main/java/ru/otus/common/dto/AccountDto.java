package ru.otus.common.dto;

import lombok.Builder;

@Builder
public record AccountDto(

    Long id,
    Long userId,
    long balance,
    String currency
) {
}

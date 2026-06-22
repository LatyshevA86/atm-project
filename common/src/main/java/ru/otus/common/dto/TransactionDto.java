package ru.otus.common.dto;

import lombok.Builder;

@Builder
public record TransactionDto(

    Long id,
    Long accountId,
    String type,
    long amount,
    String createdAt
) {
}

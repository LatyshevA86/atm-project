package ru.otus.common.dto;

import lombok.Builder;

@Builder
public record OperationRequest(

    Long accountId,
    long amount
) {
}

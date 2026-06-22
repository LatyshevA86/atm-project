package ru.otus.common.dto;

import lombok.Builder;

@Builder
public record OperationResponse(

    boolean success,
    long balance,
    String message
) {
}

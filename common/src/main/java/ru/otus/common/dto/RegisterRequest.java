package ru.otus.common.dto;

import lombok.Builder;

@Builder
public record RegisterRequest(

    String username,
    String password
) {
}

package ru.otus.common.dto;

import lombok.Builder;

@Builder
public record TokenRequest(

    String username,
    String password
) {
}

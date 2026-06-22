package ru.otus.common.dto;

import lombok.Builder;

@Builder
public record TokenResponse(

    String accessToken,
    long expiresIn
) {
}

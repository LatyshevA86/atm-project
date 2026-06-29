package ru.otus.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Ответ с JWT-токеном")
public record TokenResponse(

    @Schema(description = "JWT access token")
    String accessToken,

    @Schema(description = "Время жизни токена в секундах", example = "3600")
    long expiresIn
) {
}

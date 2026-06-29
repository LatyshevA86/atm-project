package ru.otus.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Запрос на получение JWT-токена")
public record TokenRequest(

    @Schema(description = "Имя пользователя", example = "user")
    String username,

    @Schema(description = "Пароль", example = "password")
    String password
) {
}

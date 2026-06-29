package ru.otus.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Запрос на регистрацию пользователя")
public record RegisterRequest(

    @Schema(description = "Имя пользователя", example = "newuser")
    String username,

    @Schema(description = "Пароль", example = "password")
    String password
) {
}

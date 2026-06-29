package ru.otus.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Профиль пользователя")
public record UserDto(

    @Schema(description = "Идентификатор пользователя", example = "1")
    Long id,

    @Schema(description = "Имя пользователя", example = "user")
    String username
) {
}

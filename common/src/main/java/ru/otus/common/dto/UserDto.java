package ru.otus.common.dto;

import lombok.Builder;

@Builder
public record UserDto(

    Long id,
    String username
) {
}

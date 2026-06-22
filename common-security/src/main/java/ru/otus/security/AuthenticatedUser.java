package ru.otus.security;

import lombok.Builder;

@Builder
public record AuthenticatedUser(

    Long id,
    String username
) {
}

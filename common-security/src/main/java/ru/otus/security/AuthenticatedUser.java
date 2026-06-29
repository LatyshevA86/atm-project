package ru.otus.security;

import lombok.Builder;

import java.util.Set;

@Builder
public record AuthenticatedUser(

    Long id,
    String username,
    Set<String> roles
) {
}

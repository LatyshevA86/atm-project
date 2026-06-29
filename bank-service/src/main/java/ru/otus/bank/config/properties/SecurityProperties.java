package ru.otus.bank.config.properties;

import jakarta.validation.constraints.NotBlank;

public record SecurityProperties(

    @NotBlank
    String internalToken
) {
}

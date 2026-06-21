package ru.otus.common.dto;

public record TokenResponse(String accessToken, long expiresIn) {}

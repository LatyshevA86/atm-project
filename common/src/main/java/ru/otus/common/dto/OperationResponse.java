package ru.otus.common.dto;

public record OperationResponse(boolean success, long balance, String message) {}

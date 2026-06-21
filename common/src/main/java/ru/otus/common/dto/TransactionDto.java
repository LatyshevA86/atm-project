package ru.otus.common.dto;

public record TransactionDto(Long id, Long accountId, String type, long amount, String createdAt) {}

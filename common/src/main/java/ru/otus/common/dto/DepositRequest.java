package ru.otus.common.dto;

import java.util.Map;

public record DepositRequest(Long accountId, long amount, Map<Integer, Integer> banknotes) {}

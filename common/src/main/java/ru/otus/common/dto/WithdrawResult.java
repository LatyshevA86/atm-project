package ru.otus.common.dto;

import java.util.Map;

public record WithdrawResult(long amount, long accountBalance, Map<Integer, Integer> banknotes) {}

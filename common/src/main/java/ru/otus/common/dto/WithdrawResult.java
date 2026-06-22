package ru.otus.common.dto;

import java.util.Map;
import lombok.Builder;

@Builder
public record WithdrawResult(

    long amount,
    long accountBalance,
    Map<Integer, Integer> banknotes
) {
}

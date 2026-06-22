package ru.otus.common.dto;

import java.util.Map;
import lombok.Builder;

@Builder
public record DepositRequest(

    Long accountId,
    long amount,
    Map<Integer, Integer> banknotes
) {
}

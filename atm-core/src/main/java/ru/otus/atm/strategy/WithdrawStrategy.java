package ru.otus.atm.strategy;

import java.util.Map;
import ru.otus.atm.storage.CashStorage;

/**
 * Стратегия выдачи банкнот.
 */
public interface WithdrawStrategy {

    Map<ru.otus.atm.Denomination, Integer> calculateWithdrawal(long amount, CashStorage storage);
}

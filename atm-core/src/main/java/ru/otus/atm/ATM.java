package ru.otus.atm;

import java.util.Map;

/**
 * Интерфейс банкомата.
 */
public interface ATM {

    void deposit(Denomination denomination, int count);

    void deposit(Map<Denomination, Integer> banknotes);

    Map<Denomination, Integer> withdraw(long amount);

    long getBalance();
}

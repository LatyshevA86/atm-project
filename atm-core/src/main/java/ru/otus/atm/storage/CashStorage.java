package ru.otus.atm.storage;

import ru.otus.atm.Denomination;

/**
 * Интерфейс хранилища денежных средств банкомата.
 */
public interface CashStorage {

    void addBanknotes(Denomination denomination, int count);

    void withdrawBanknotes(Denomination denomination, int count);

    long getTotalBalance();

    int getBanknoteCount(Denomination denomination);
}

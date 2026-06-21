package ru.otus.atm.cell;

import ru.otus.atm.Denomination;

/**
 * Интерфейс ячейки банкомата для хранения банкнот одного номинала.
 */
public interface Cell {

    Denomination getDenomination();

    int getCount();

    void add(int count);

    void withdraw(int count);

    default long getTotal() {
        return (long) getDenomination().getValue() * getCount();
    }
}

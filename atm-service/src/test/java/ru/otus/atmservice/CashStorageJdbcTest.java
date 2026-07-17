package ru.otus.atmservice;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import ru.otus.atm.Denomination;

class CashStorageJdbcTest extends AbstractIntegrationTest {

    @Test
    void shouldUpdateCashCells() {
        int initial = cashStorage.getBanknoteCount(Denomination.FIFTY);
        cashStorage.addBanknotes(Denomination.FIFTY, 5);
        assertThat(cashStorage.getBanknoteCount(Denomination.FIFTY)).isEqualTo(initial + 5);
        cashStorage.withdrawBanknotes(Denomination.FIFTY, 5);
        assertThat(cashStorage.getBanknoteCount(Denomination.FIFTY)).isEqualTo(initial);
    }
}

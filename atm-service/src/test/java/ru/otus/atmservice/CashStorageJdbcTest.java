package ru.otus.atmservice;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.otus.atm.Denomination;
import ru.otus.atmservice.storage.JdbcCashStorage;

@SpringBootTest
class CashStorageJdbcTest extends PostgresContainerTest {

    @Autowired
    private JdbcCashStorage cashStorage;

    @Test
    void shouldUpdateCashCells() {
        int initial = cashStorage.getBanknoteCount(Denomination.FIFTY);
        cashStorage.addBanknotes(Denomination.FIFTY, 5);
        assertThat(cashStorage.getBanknoteCount(Denomination.FIFTY)).isEqualTo(initial + 5);
        cashStorage.withdrawBanknotes(Denomination.FIFTY, 5);
        assertThat(cashStorage.getBanknoteCount(Denomination.FIFTY)).isEqualTo(initial);
    }
}

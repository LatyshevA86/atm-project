package ru.otus.atmservice.storage;

import jakarta.annotation.PostConstruct;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.atm.Denomination;
import ru.otus.atm.storage.CashStorage;
import ru.otus.atmservice.model.CashCell;
import ru.otus.atmservice.repository.CashCellRepository;

@Component
public class JdbcCashStorage implements CashStorage {

    private final CashCellRepository cashCellRepository;
    private final Map<Denomination, Integer> cache = new EnumMap<>(Denomination.class);

    public JdbcCashStorage(CashCellRepository cashCellRepository) {
        this.cashCellRepository = cashCellRepository;
    }

    @PostConstruct
    public void init() {
        reload();
    }

    public void reload() {
        cache.clear();
        for (Denomination denomination : Denomination.values()) {
            int count = cashCellRepository
                    .findById(denomination.getValue())
                    .map(CashCell::getCount)
                    .orElse(0);
            cache.put(denomination, count);
        }
    }

    @Override
    @Transactional
    public void addBanknotes(Denomination denomination, int count) {
        int newCount = getBanknoteCount(denomination) + count;
        saveCount(denomination, newCount);
    }

    @Override
    @Transactional
    public void withdrawBanknotes(Denomination denomination, int count) {
        int current = getBanknoteCount(denomination);
        if (count > current) {
            throw new ru.otus.atm.exception.ATMException("Недостаточно банкнот");
        }
        saveCount(denomination, current - count);
    }

    @Override
    public long getTotalBalance() {
        return cache.entrySet().stream()
                .mapToLong(entry -> (long) entry.getKey().getValue() * entry.getValue())
                .sum();
    }

    @Override
    public int getBanknoteCount(Denomination denomination) {
        return cache.getOrDefault(denomination, 0);
    }

    public Map<Denomination, Integer> getAllCounts() {
        return Map.copyOf(cache);
    }

    private void saveCount(Denomination denomination, int count) {
        CashCell cell = cashCellRepository.findById(denomination.getValue()).orElseGet(() -> {
            CashCell newCell = new CashCell();
            newCell.setDenomination(denomination.getValue());
            return newCell;
        });
        cell.setCount(count);
        cashCellRepository.save(cell);
        cache.put(denomination, count);
    }
}

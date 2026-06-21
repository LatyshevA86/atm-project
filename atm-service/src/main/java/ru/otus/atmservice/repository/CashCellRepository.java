package ru.otus.atmservice.repository;

import org.springframework.data.repository.ListCrudRepository;
import ru.otus.atmservice.model.CashCell;

public interface CashCellRepository extends ListCrudRepository<CashCell, Integer> {}

package ru.otus.bank.repository;

import java.util.List;
import org.springframework.data.repository.ListCrudRepository;
import ru.otus.bank.model.Transaction;

public interface TransactionRepository extends ListCrudRepository<Transaction, Long> {

    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId);
}

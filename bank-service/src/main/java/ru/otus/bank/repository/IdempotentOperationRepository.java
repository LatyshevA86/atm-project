package ru.otus.bank.repository;

import org.springframework.data.repository.CrudRepository;
import ru.otus.bank.model.IdempotentOperation;

public interface IdempotentOperationRepository extends CrudRepository<IdempotentOperation, String> {
}

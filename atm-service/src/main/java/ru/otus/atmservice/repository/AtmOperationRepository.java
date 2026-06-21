package ru.otus.atmservice.repository;

import org.springframework.data.repository.ListCrudRepository;
import ru.otus.atmservice.model.AtmOperation;

public interface AtmOperationRepository extends ListCrudRepository<AtmOperation, Long> {}

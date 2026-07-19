package ru.otus.bank.repository;

import ru.otus.bank.model.InboxMessage;
import org.springframework.data.repository.CrudRepository;

public interface InboxMessageRepository extends CrudRepository<InboxMessage, String> {
}

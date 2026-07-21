package ru.otus.bank.repository;

import java.util.List;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import ru.otus.bank.model.InboxMessage;

public interface InboxMessageRepository extends CrudRepository<InboxMessage, String> {

    @Query("SELECT * FROM bank.inbox WHERE processed_at IS NULL ORDER BY created_at ASC LIMIT 100")
    List<InboxMessage> findUnprocessed();
}

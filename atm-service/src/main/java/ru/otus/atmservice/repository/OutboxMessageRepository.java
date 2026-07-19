package ru.otus.atmservice.repository;

import java.util.List;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import ru.otus.atmservice.model.OutboxMessage;

public interface OutboxMessageRepository extends CrudRepository<OutboxMessage, Long> {

    @Query("SELECT * FROM atm.outbox WHERE published_at IS NULL ORDER BY id ASC LIMIT 100")
    List<OutboxMessage> findUnpublished();
}

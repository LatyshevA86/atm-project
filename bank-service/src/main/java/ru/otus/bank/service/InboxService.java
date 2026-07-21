package ru.otus.bank.service;

import java.sql.SQLException;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.bank.model.InboxMessage;
import ru.otus.bank.repository.InboxMessageRepository;

@Service
@RequiredArgsConstructor
public class InboxService {

    private final InboxMessageRepository inboxMessageRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean registerIfNew(String eventId, String topic, String payload) {
        if (inboxMessageRepository.existsById(eventId)) {
            return false;
        }
        try {
            inboxMessageRepository.save(InboxMessage.builder()
                    .eventId(eventId)
                    .topic(topic)
                    .payload(payload)
                    .createdAt(OffsetDateTime.now())
                    .processedAt(null)
                    .build());
            return true;
        } catch (RuntimeException ex) {
            if (isDuplicateKey(ex)) {
                return false;
            }
            throw ex;
        }
    }

    private boolean isDuplicateKey(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof DataIntegrityViolationException) {
                return true;
            }
            if (current instanceof SQLException sqlEx && "23505".equals(sqlEx.getSQLState())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}

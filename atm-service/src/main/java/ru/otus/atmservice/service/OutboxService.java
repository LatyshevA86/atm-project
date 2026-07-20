package ru.otus.atmservice.service;

import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.atmservice.model.OutboxMessage;
import ru.otus.atmservice.repository.OutboxMessageRepository;
import ru.otus.atmservice.utils.JsonUtils;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxMessageRepository outboxMessageRepository;
    private final JsonUtils jsonUtils;

    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueueConfirmed(String topic, String eventId, Object event) {
        save(topic, eventId, jsonUtils.writeValueAsString(event));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enqueueError(String topic, String eventId, Object event) {
        save(topic, eventId, jsonUtils.writeValueAsString(event));
    }

    private void save(String topic, String eventId, String payload) {
        OutboxMessage message = OutboxMessage.builder()
                .eventId(eventId)
                .topic(topic)
                .payload(payload)
                .createdAt(OffsetDateTime.now())
                .build();
        outboxMessageRepository.save(message);
    }
}

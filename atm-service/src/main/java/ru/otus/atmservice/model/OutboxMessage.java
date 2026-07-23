package ru.otus.atmservice.model;

import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "atm", name = "outbox")
public class OutboxMessage {

    @Id
    private Long id;

    @Column("event_id")
    private String eventId;

    private String topic;
    private String payload;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("published_at")
    private OffsetDateTime publishedAt;
}

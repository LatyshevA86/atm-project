package ru.otus.bank.model;

import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "bank", name = "inbox")
public class InboxMessage implements Persistable<String> {

    @Id
    @Column("event_id")
    private String eventId;

    @Transient
    @Builder.Default
    private boolean isNew = true;

    private String topic;

    private String payload;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("processed_at")
    private OffsetDateTime processedAt;

    @Override
    public String getId() {
        return eventId;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }
}

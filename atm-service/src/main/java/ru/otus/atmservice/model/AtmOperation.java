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
@Table(schema = "atm", name = "operations")
public class AtmOperation {

    @Id
    private Long id;

    @Column("account_id")
    private Long accountId;

    private String type;
    private long amount;
    private String banknotes;

    @Column("created_at")
    private OffsetDateTime createdAt;
}

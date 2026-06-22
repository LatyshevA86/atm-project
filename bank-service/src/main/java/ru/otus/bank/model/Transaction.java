package ru.otus.bank.model;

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
@Table(schema = "bank", name = "transactions")
public class Transaction {

    @Id
    private Long id;

    @Column("account_id")
    private Long accountId;

    private String type;
    private long amount;

    @Column("created_at")
    private OffsetDateTime createdAt;
}

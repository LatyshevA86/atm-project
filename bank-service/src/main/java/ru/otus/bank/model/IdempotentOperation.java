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
import ru.otus.bank.enumerator.TransactionType;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "bank", name = "idempotent_operations")
public class IdempotentOperation implements Persistable<String> {

    @Id
    @Column("idempotency_key")
    private String idempotencyKey;

    @Transient
    @Builder.Default
    private boolean isNew = true;

    @Column("account_id")
    private Long accountId;

    @Column("operation_type")
    private TransactionType operationType;

    private long amount;

    @Column("response_success")
    private boolean responseSuccess;

    @Column("response_balance")
    private long responseBalance;

    @Column("response_message")
    private String responseMessage;

    @Column("response_transaction_id")
    private Long responseTransactionId;

    @Column("response_status")
    private String responseStatus;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Override
    public String getId() {
        return idempotencyKey;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }
}

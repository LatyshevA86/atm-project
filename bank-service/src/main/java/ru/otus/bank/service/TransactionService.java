package ru.otus.bank.service;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.otus.bank.enumerator.TransactionType;
import ru.otus.bank.mapper.DtoMapper;
import ru.otus.bank.model.Transaction;
import ru.otus.bank.repository.TransactionRepository;
import ru.otus.common.dto.TransactionDto;

import static ru.otus.bank.enumerator.TransactionStatus.PENDING_CONFIRMATION;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final DtoMapper dtoMapper;

    public Transaction savePending(Long accountId, TransactionType type, long amount) {
        OffsetDateTime now = OffsetDateTime.now();
        Transaction transaction = Transaction.builder()
                .accountId(accountId)
                .type(type)
                .amount(amount)
                .status(PENDING_CONFIRMATION)
                .createdAt(now)
                .updatedAt(now)
                .build();
        return transactionRepository.save(transaction);
    }

    public List<TransactionDto> findByAccountId(Long accountId) {
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(dtoMapper::toTransactionDto)
                .toList();
    }
}

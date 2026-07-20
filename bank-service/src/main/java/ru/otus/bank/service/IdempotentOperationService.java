package ru.otus.bank.service;

import java.time.OffsetDateTime;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.otus.bank.enumerator.TransactionType;
import ru.otus.bank.mapper.DtoMapper;
import ru.otus.bank.model.IdempotentOperation;
import ru.otus.bank.repository.IdempotentOperationRepository;
import ru.otus.common.dto.OperationResponse;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static ru.otus.bank.constants.IdempotencyMessageConstants.KEY_CONFLICT;
import static ru.otus.bank.constants.IdempotencyMessageConstants.KEY_REQUIRED;

@Service
@RequiredArgsConstructor
public class IdempotentOperationService {

    private final IdempotentOperationRepository idempotentOperationRepository;
    private final DtoMapper dtoMapper;

    public OperationResponse execute(
            String idempotencyKey,
            Long accountId,
            TransactionType operationType,
            long amount,
            Supplier<OperationResponse> operation) {
        validateIdempotencyKey(idempotencyKey);
        return idempotentOperationRepository
                .findById(idempotencyKey)
                .map(stored -> resolveStoredOperation(stored, accountId, operationType, amount))
                .orElseGet(() -> performAndStore(idempotencyKey, accountId, operationType, amount, operation));
    }

    private OperationResponse performAndStore(
            String idempotencyKey,
            Long accountId,
            TransactionType operationType,
            long amount,
            Supplier<OperationResponse> operation) {
        OperationResponse response = operation.get();
        try {
            save(idempotencyKey, accountId, operationType, amount, response);
            return response;
        } catch (DataIntegrityViolationException ex) {
            return idempotentOperationRepository
                    .findById(idempotencyKey)
                    .map(stored -> resolveStoredOperation(stored, accountId, operationType, amount))
                    .orElseThrow(() -> ex);
        }
    }

    private OperationResponse resolveStoredOperation(
            IdempotentOperation stored,
            Long accountId,
            TransactionType operationType,
            long amount) {
        if (matchesFingerprint(stored, accountId, operationType, amount)) {
            return dtoMapper.toOperationResponse(stored);
        }
        throw new ResponseStatusException(CONFLICT, KEY_CONFLICT);
    }

    private void validateIdempotencyKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, KEY_REQUIRED);
        }
    }

    private boolean matchesFingerprint(
            IdempotentOperation stored,
            Long accountId,
            TransactionType operationType,
            long amount) {
        return stored.getAccountId().equals(accountId)
                && stored.getOperationType() == operationType
                && stored.getAmount() == amount;
    }

    private void save(
            String idempotencyKey,
            Long accountId,
            TransactionType operationType,
            long amount,
            OperationResponse response) {
        IdempotentOperation operation = IdempotentOperation.builder()
                .idempotencyKey(idempotencyKey)
                .accountId(accountId)
                .operationType(operationType)
                .amount(amount)
                .responseSuccess(response.success())
                .responseBalance(response.balance())
                .responseMessage(response.message())
                .responseTransactionId(response.transactionId())
                .responseStatus(response.status())
                .createdAt(OffsetDateTime.now())
                .build();
        idempotentOperationRepository.save(operation);
    }
}

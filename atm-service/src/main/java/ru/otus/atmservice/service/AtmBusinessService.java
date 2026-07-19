package ru.otus.atmservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.atm.ATM;
import ru.otus.atm.Denomination;
import ru.otus.atm.exception.ATMException;
import ru.otus.atmservice.client.RoutingClient;
import ru.otus.atmservice.constants.OutboxErrorReasonConstants;
import ru.otus.atmservice.enumerator.AtmOperationType;
import ru.otus.atmservice.model.AtmOperation;
import ru.otus.atmservice.repository.AtmOperationRepository;
import ru.otus.atmservice.storage.JdbcCashStorage;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.WithdrawResult;

@Service
@RequiredArgsConstructor
public class AtmBusinessService {

    private final ATM atm;
    private final JdbcCashStorage cashStorage;
    private final RoutingClient routingClient;
    private final AtmOperationRepository operationRepository;
    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;

    public AccountDto getAccount() {
        return routingClient.getMyAccount();
    }

    public long getAtmBalance() {
        return atm.getBalance();
    }

    public Map<Denomination, Integer> getCashCells() {
        return cashStorage.getAllCounts();
    }

    @Transactional
    public WithdrawResult withdraw(long amount, boolean admin) {
        if (admin) {
            Map<Denomination, Integer> banknotes = atm.withdraw(amount);
            saveOperation(null, AtmOperationType.ADMIN_WITHDRAW, amount, banknotes);
            return WithdrawResult.builder()
                    .amount(amount)
                    .accountBalance(0)
                    .banknotes(toIntegerMap(banknotes))
                    .build();
        }
        AccountDto account = routingClient.getMyAccount();
        String idempotencyKey = UUID.randomUUID().toString();
        OperationResponse response = routingClient.withdraw(account.id(), amount, idempotencyKey);
        if (!response.success()) {
            throw new ATMException(response.message());
        }
        Map<Denomination, Integer> banknotes;
        try {
            banknotes = atm.withdraw(amount);
        } catch (Exception ex) {
            outboxService.enqueueError(
                    response.transactionId(),
                    account.id(),
                    "DEBIT",
                    amount,
                    OutboxErrorReasonConstants.CASH_OPERATION_FAILED);
            throw ex;
        }
        saveOperation(account.id(), AtmOperationType.WITHDRAW, amount, banknotes);
        outboxService.enqueueConfirmed(response.transactionId(), account.id(), "DEBIT", amount);
        return WithdrawResult.builder()
                .amount(amount)
                .accountBalance(response.balance())
                .banknotes(toIntegerMap(banknotes))
                .build();
    }

    @Transactional
    public OperationResponse deposit(Map<Denomination, Integer> banknotes, boolean admin) {
        long amount = banknotes.entrySet().stream()
                .mapToLong(entry -> (long) entry.getKey().getValue() * entry.getValue())
                .sum();
        if (amount <= 0) {
            throw new ATMException("Сумма внесения должна быть положительной");
        }
        if (admin) {
            atm.deposit(banknotes);
            saveOperation(null, AtmOperationType.ADMIN_DEPOSIT, amount, banknotes);
            return OperationResponse.builder()
                    .success(true)
                    .balance(0)
                    .message("Внесение успешно")
                    .transactionId(null)
                    .status(null)
                    .build();
        }
        AccountDto account = routingClient.getMyAccount();
        String idempotencyKey = UUID.randomUUID().toString();
        OperationResponse response = routingClient.deposit(account.id(), amount, idempotencyKey);
        if (!response.success()) {
            throw new ATMException(response.message());
        }
        try {
            atm.deposit(banknotes);
        } catch (Exception ex) {
            outboxService.enqueueError(
                    response.transactionId(),
                    account.id(),
                    "CREDIT",
                    amount,
                    OutboxErrorReasonConstants.CASH_OPERATION_FAILED);
            throw ex;
        }
        saveOperation(account.id(), AtmOperationType.DEPOSIT, amount, banknotes);
        outboxService.enqueueConfirmed(response.transactionId(), account.id(), "CREDIT", amount);
        return response;
    }

    private void saveOperation(Long accountId, AtmOperationType type, long amount, Map<Denomination, Integer> banknotes) {
        AtmOperation operation = AtmOperation.builder()
                .accountId(accountId)
                .type(type.name())
                .amount(amount)
                .banknotes(toJson(banknotes))
                .createdAt(OffsetDateTime.now())
                .build();
        operationRepository.save(operation);
    }

    private String toJson(Map<Denomination, Integer> banknotes) {
        try {
            Map<String, Integer> payload = banknotes.entrySet().stream()
                    .collect(Collectors.toMap(
                            entry -> String.valueOf(entry.getKey().getValue()),
                            Map.Entry::getValue,
                            (a, b) -> b,
                            LinkedHashMap::new));
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            throw new ATMException("Ошибка сериализации банкнот");
        }
    }

    private Map<Integer, Integer> toIntegerMap(Map<Denomination, Integer> banknotes) {
        return banknotes.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().getValue(), Map.Entry::getValue, (a, b) -> b, LinkedHashMap::new));
    }
}

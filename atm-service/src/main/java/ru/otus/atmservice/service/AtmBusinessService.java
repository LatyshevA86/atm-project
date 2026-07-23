package ru.otus.atmservice.service;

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
import ru.otus.atmservice.config.properties.ApplicationProperties;
import ru.otus.atmservice.enumerator.AtmOperationType;
import ru.otus.atmservice.model.AtmOperation;
import ru.otus.atmservice.repository.AtmOperationRepository;
import ru.otus.atmservice.storage.JdbcCashStorage;
import ru.otus.atmservice.utils.JsonUtils;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.TransactionConfirmedEvent;
import ru.otus.common.dto.TransactionErrorEvent;
import ru.otus.common.dto.WithdrawResult;

import static ru.otus.atmservice.constants.AtmMessageConstants.DEPOSIT_AMOUNT_MUST_BE_POSITIVE;
import static ru.otus.atmservice.constants.AtmMessageConstants.DEPOSIT_SUCCESS;
import static ru.otus.atmservice.constants.OutboxConstants.CASH_OPERATION_FAILED;
import static ru.otus.atmservice.enumerator.AtmOperationType.ADMIN_DEPOSIT;
import static ru.otus.atmservice.enumerator.AtmOperationType.ADMIN_WITHDRAW;
import static ru.otus.atmservice.enumerator.AtmOperationType.DEPOSIT;
import static ru.otus.atmservice.enumerator.AtmOperationType.WITHDRAW;
import static ru.otus.common.constants.TransactionConstants.CREDIT;
import static ru.otus.common.constants.TransactionConstants.DEBIT;

@Service
@RequiredArgsConstructor
public class AtmBusinessService {

    private final ATM atm;
    private final JdbcCashStorage cashStorage;
    private final RoutingClient routingClient;
    private final AtmOperationRepository operationRepository;
    private final OutboxService outboxService;
    private final JsonUtils jsonUtils;
    private final ApplicationProperties properties;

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
            saveOperation(null, ADMIN_WITHDRAW, amount, banknotes);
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
        
        Map<Denomination, Integer> banknotes = withdrawBanknotes(amount, response, account);
        enqueueConfirmed(response, account, DEBIT, amount);
        
        return WithdrawResult.builder()
                .amount(amount)
                .accountBalance(response.balance())
                .banknotes(toIntegerMap(banknotes))
                .build();
    }

    private Map<Denomination, Integer> withdrawBanknotes(long amount, OperationResponse response, AccountDto account) {
        try {
            Map<Denomination, Integer> banknotes = atm.withdraw(amount);
            saveOperation(account.id(), WITHDRAW, amount, banknotes);
            return banknotes;
        } catch (Exception ex) {
            enqueueError(amount, response, account, DEBIT);
            throw ex;
        }
    }

    private void enqueueConfirmed(OperationResponse response, AccountDto account, String type, long amount) {
        TransactionConfirmedEvent event = TransactionConfirmedEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .transactionId(response.transactionId())
            .accountId(account.id())
            .type(type)
            .amount(amount)
            .occurredAt(OffsetDateTime.now().toString())
            .build();
        String confirmedTopic = properties.kafka().topics().transactionConfirmedEvents();
        outboxService.enqueueConfirmed(confirmedTopic, event.eventId(), event);
    }

    private void enqueueError(long amount, OperationResponse response, AccountDto account, String type) {
        TransactionErrorEvent event = TransactionErrorEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .transactionId(response.transactionId())
            .accountId(account.id())
            .type(type)
            .amount(amount)
            .occurredAt(OffsetDateTime.now().toString())
            .reason(CASH_OPERATION_FAILED)
            .build();
        String errorTopic = properties.kafka().topics().transactionErrorsEvents();
        outboxService.enqueueError(errorTopic, event.eventId(), event);
    }

    @Transactional
    public OperationResponse deposit(Map<Denomination, Integer> banknotes, boolean admin) {
        long amount = banknotes.entrySet().stream()
                .mapToLong(entry -> (long) entry.getKey().getValue() * entry.getValue())
                .sum();
        if (amount <= 0) {
            throw new ATMException(DEPOSIT_AMOUNT_MUST_BE_POSITIVE);
        }
        if (admin) {
            atm.deposit(banknotes);
            saveOperation(null, ADMIN_DEPOSIT, amount, banknotes);
            return OperationResponse.builder()
                    .success(true)
                    .balance(0)
                    .message(DEPOSIT_SUCCESS)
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

        makeDeposit(banknotes, amount, response, account);
        enqueueConfirmed(response, account, CREDIT, amount);
        return response;
    }

    private void makeDeposit(Map<Denomination, Integer> banknotes, long amount, OperationResponse response, AccountDto account) {
        try {
            atm.deposit(banknotes);
            saveOperation(account.id(), DEPOSIT, amount, banknotes);
        } catch (Exception ex) {
            enqueueError(amount, response, account, CREDIT);
            throw ex;
        }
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
        Map<String, Integer> payload = banknotes.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> String.valueOf(entry.getKey().getValue()),
                Map.Entry::getValue,
                (a, b) -> b,
                LinkedHashMap::new));
        return jsonUtils.writeValueAsString(payload);
    }

    private Map<Integer, Integer> toIntegerMap(Map<Denomination, Integer> banknotes) {
        return banknotes.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().getValue(), Map.Entry::getValue, (a, b) -> b, LinkedHashMap::new));
    }
}

package ru.otus.atmservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.atm.ATM;
import ru.otus.atm.Denomination;
import ru.otus.atm.exception.ATMException;
import ru.otus.atmservice.client.RoutingClient;
import ru.otus.atmservice.model.AtmOperation;
import ru.otus.atmservice.repository.AtmOperationRepository;
import ru.otus.atmservice.storage.JdbcCashStorage;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.WithdrawResult;

@Service
public class AtmBusinessService {

    private final ATM atm;
    private final JdbcCashStorage cashStorage;
    private final RoutingClient routingClient;
    private final AtmOperationRepository operationRepository;
    private final ObjectMapper objectMapper;

    public AtmBusinessService(
            ATM atm,
            JdbcCashStorage cashStorage,
            RoutingClient routingClient,
            AtmOperationRepository operationRepository,
            ObjectMapper objectMapper) {
        this.atm = atm;
        this.cashStorage = cashStorage;
        this.routingClient = routingClient;
        this.operationRepository = operationRepository;
        this.objectMapper = objectMapper;
    }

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
    public WithdrawResult withdraw(long amount) {
        AccountDto account = routingClient.getMyAccount();
        Map<Denomination, Integer> banknotes = atm.withdraw(amount);
        OperationResponse response = routingClient.withdraw(account.id(), amount);
        if (!response.success()) {
            banknotes.forEach(atm::deposit);
            throw new ATMException(response.message());
        }
        saveOperation(account.id(), "WITHDRAW", amount, banknotes);
        return new WithdrawResult(amount, response.balance(), toIntegerMap(banknotes));
    }

    @Transactional
    public OperationResponse deposit(Map<Denomination, Integer> banknotes) {
        long amount = banknotes.entrySet().stream()
                .mapToLong(entry -> (long) entry.getKey().getValue() * entry.getValue())
                .sum();
        if (amount <= 0) {
            throw new ATMException("Сумма внесения должна быть положительной");
        }
        AccountDto account = routingClient.getMyAccount();
        OperationResponse response = routingClient.deposit(account.id(), amount);
        if (!response.success()) {
            throw new ATMException(response.message());
        }
        atm.deposit(banknotes);
        saveOperation(account.id(), "DEPOSIT", amount, banknotes);
        return response;
    }

    private void saveOperation(Long accountId, String type, long amount, Map<Denomination, Integer> banknotes) {
        AtmOperation operation = new AtmOperation();
        operation.setAccountId(accountId);
        operation.setType(type);
        operation.setAmount(amount);
        operation.setBanknotes(toJson(banknotes));
        operation.setCreatedAt(OffsetDateTime.now());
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

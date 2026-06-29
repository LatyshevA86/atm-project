package ru.otus.bank.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.otus.bank.constants.CurrencyCodeConstants;
import ru.otus.bank.enumerator.TransactionType;
import ru.otus.bank.model.Account;
import ru.otus.bank.model.Transaction;
import ru.otus.bank.repository.AccountRepository;
import ru.otus.bank.repository.TransactionRepository;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.TransactionDto;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountDto getAccount(Long id) {
        return toDto(findAccount(id));
    }

    public AccountDto getAccountByUserId(Long userId) {
        return accountRepository
                .findByUserId(userId)
                .map(this::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    @Transactional
    public OperationResponse debit(Long accountId, OperationRequest request) {
        Account account = findAccount(accountId);
        if (request.amount() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }
        if (account.getBalance() < request.amount()) {
            return OperationResponse.builder()
                    .success(false)
                    .balance(account.getBalance())
                    .message("Insufficient funds")
                    .build();
        }
        account.setBalance(account.getBalance() - request.amount());
        accountRepository.save(account);
        saveTransaction(accountId, TransactionType.DEBIT, request.amount());
        return OperationResponse.builder()
                .success(true)
                .balance(account.getBalance())
                .message("Debit successful")
                .build();
    }

    @Transactional
    public OperationResponse credit(Long accountId, OperationRequest request) {
        Account account = findAccount(accountId);
        if (request.amount() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }
        account.setBalance(account.getBalance() + request.amount());
        accountRepository.save(account);
        saveTransaction(accountId, TransactionType.CREDIT, request.amount());
        return OperationResponse.builder()
                .success(true)
                .balance(account.getBalance())
                .message("Credit successful")
                .build();
    }

    public List<TransactionDto> getTransactions(Long accountId) {
        findAccount(accountId);
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public AccountDto createAccount(Long userId) {
        if (accountRepository.findByUserId(userId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists");
        }
        Account account = Account.builder()
                .userId(userId)
                .balance(0)
                .currency(CurrencyCodeConstants.RUB)
                .build();
        return toDto(accountRepository.save(account));
    }

    private Account findAccount(Long accountId) {
        return accountRepository
                .findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private void saveTransaction(Long accountId, TransactionType type, long amount) {
        Transaction transaction = Transaction.builder()
                .accountId(accountId)
                .type(type)
                .amount(amount)
                .createdAt(LocalDateTime.now(ZoneId.systemDefault()))
                .build();
        transactionRepository.save(transaction);
    }

    private AccountDto toDto(Account account) {
        return AccountDto.builder()
                .id(account.getId())
                .userId(account.getUserId())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .build();
    }

    private TransactionDto toDto(Transaction transaction) {
        return TransactionDto.builder()
                .id(transaction.getId())
                .accountId(transaction.getAccountId())
                .type(transaction.getType().name())
                .amount(transaction.getAmount())
                .createdAt(transaction.getCreatedAt().toString())
                .build();
    }
}

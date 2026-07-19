package ru.otus.bank.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.otus.bank.constants.CurrencyCodeConstants;
import ru.otus.bank.enumerator.TransactionType;
import ru.otus.bank.mapper.DtoMapper;
import ru.otus.bank.model.Account;
import ru.otus.bank.model.Transaction;
import ru.otus.bank.repository.AccountRepository;
import ru.otus.common.constants.TransactionStatusConstants;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.TransactionDto;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;
    private final IdempotentOperationService idempotentOperationService;
    private final DtoMapper dtoMapper;

    public AccountDto getAccount(Long id) {
        return dtoMapper.toAccountDto(findAccount(id));
    }

    public AccountDto getAccountByUserId(Long userId) {
        return accountRepository
                .findByUserId(userId)
                .map(dtoMapper::toAccountDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    @Transactional
    public OperationResponse debit(Long accountId, OperationRequest request, String idempotencyKey) {
        return idempotentOperationService.execute(
                idempotencyKey,
                accountId,
                TransactionType.DEBIT,
                request.amount(),
                () -> doDebit(accountId, request));
    }

    @Transactional
    public OperationResponse credit(Long accountId, OperationRequest request, String idempotencyKey) {
        return idempotentOperationService.execute(
                idempotencyKey,
                accountId,
                TransactionType.CREDIT,
                request.amount(),
                () -> doCredit(accountId, request));
    }

    public List<TransactionDto> getTransactions(Long accountId) {
        findAccount(accountId);
        return transactionService.findByAccountId(accountId);
    }

    @Transactional
    public AccountDto createAccount(Long userId) {
        if (accountRepository.findByUserId(userId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists");
        }
        Account account = Account.builder()
                .userId(userId)
                .balance(0)
                .heldAmount(0)
                .currency(CurrencyCodeConstants.RUB)
                .build();
        return dtoMapper.toAccountDto(accountRepository.save(account));
    }

    private OperationResponse doDebit(Long accountId, OperationRequest request) {
        Account account = findAccount(accountId);
        if (request.amount() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }
        long available = account.getBalance() - account.getHeldAmount();
        if (available < request.amount()) {
            return OperationResponse.builder()
                    .success(false)
                    .balance(account.getBalance())
                    .message("Insufficient funds")
                    .transactionId(null)
                    .status(null)
                    .build();
        }
        account.setHeldAmount(account.getHeldAmount() + request.amount());
        accountRepository.save(account);
        Transaction transaction = transactionService.savePending(accountId, TransactionType.DEBIT, request.amount());
        return OperationResponse.builder()
                .success(true)
                .balance(account.getBalance())
                .message("Debit pending confirmation")
                .transactionId(transaction.getId())
                .status(TransactionStatusConstants.PENDING_CONFIRMATION)
                .build();
    }

    private OperationResponse doCredit(Long accountId, OperationRequest request) {
        Account account = findAccount(accountId);
        if (request.amount() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }
        Transaction transaction = transactionService.savePending(accountId, TransactionType.CREDIT, request.amount());
        return OperationResponse.builder()
                .success(true)
                .balance(account.getBalance())
                .message("Credit pending confirmation")
                .transactionId(transaction.getId())
                .status(TransactionStatusConstants.PENDING_CONFIRMATION)
                .build();
    }

    private Account findAccount(Long accountId) {
        return accountRepository
                .findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }
}

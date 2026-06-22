package ru.otus.bank;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.otus.bank.service.AccountService;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;

@SpringBootTest
class AccountServiceIntegrationTest extends PostgresContainerTest {

    @Autowired
    private AccountService accountService;

    @Test
    void shouldDebitAndCreditAccount() {
        AccountDto account = accountService.getAccountByUserId(1L);
        long initialBalance = account.balance();

        OperationResponse debitResponse = accountService.debit(
                account.id(),
                OperationRequest.builder()
                        .accountId(account.id())
                        .amount(5000)
                        .build());
        assertThat(debitResponse.success()).isTrue();
        assertThat(debitResponse.balance()).isEqualTo(initialBalance - 5000);

        OperationResponse creditResponse = accountService.credit(
                account.id(),
                OperationRequest.builder()
                        .accountId(account.id())
                        .amount(3000)
                        .build());
        assertThat(creditResponse.success()).isTrue();
        assertThat(creditResponse.balance()).isEqualTo(initialBalance - 2000);
    }

    @Test
    void shouldRejectDebitWhenInsufficientFunds() {
        AccountDto account = accountService.getAccountByUserId(1L);

        OperationResponse response = accountService.debit(
                account.id(),
                OperationRequest.builder()
                        .accountId(account.id())
                        .amount(account.balance() + 1)
                        .build());

        assertThat(response.success()).isFalse();
        assertThat(response.message()).contains("Insufficient");
    }
}

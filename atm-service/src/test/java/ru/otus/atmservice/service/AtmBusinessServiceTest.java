package ru.otus.atmservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.otus.atm.Denomination;
import ru.otus.atmservice.AbstractIntegrationTest;
import ru.otus.atmservice.client.RoutingClient;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationResponse;

class AtmBusinessServiceTest extends AbstractIntegrationTest {

    @MockitoBean
    private RoutingClient routingClient;

    @Test
    void adminWithdrawShouldNotCallRouting() {
        long operationsBefore = operationRepository.count();

        var result = atmBusinessService.withdraw(2000, true);

        verify(routingClient, never()).getMyAccount();
        verify(routingClient, never()).withdraw(anyLong(), anyLong(), anyString());
        assertThat(result.amount()).isEqualTo(2000);
        assertThat(operationRepository.count()).isEqualTo(operationsBefore + 1);
    }

    @Test
    void userWithdrawShouldCallRouting() {
        AccountDto account = AccountDto.builder()
                .id(1L)
                .userId(1L)
                .balance(10000)
                .currency("RUB")
                .build();
        when(routingClient.getMyAccount()).thenReturn(account);
        when(routingClient.withdraw(eq(1L), eq(2000L), anyString()))
                .thenReturn(OperationResponse.builder()
                        .success(true)
                        .balance(10000)
                        .message("ok")
                        .transactionId(1L)
                        .status("PENDING_CONFIRMATION")
                        .build());

        var result = atmBusinessService.withdraw(2000, false);

        verify(routingClient).getMyAccount();
        verify(routingClient).withdraw(eq(1L), eq(2000L), anyString());
        assertThat(result.accountBalance()).isEqualTo(10000);
    }

    @Test
    void adminDepositShouldNotCallRouting() {
        Map<Denomination, Integer> banknotes = new EnumMap<>(Denomination.class);
        banknotes.put(Denomination.ONE_THOUSAND, 1);
        int countBefore = cashStorage.getBanknoteCount(Denomination.ONE_THOUSAND);

        atmBusinessService.deposit(banknotes, true);

        verify(routingClient, never()).getMyAccount();
        verify(routingClient, never()).deposit(anyLong(), anyLong(), anyString());
        assertThat(cashStorage.getBanknoteCount(Denomination.ONE_THOUSAND)).isEqualTo(countBefore + 1);
    }

    @Test
    void userDepositShouldCallRouting() {
        Map<Denomination, Integer> banknotes = new EnumMap<>(Denomination.class);
        banknotes.put(Denomination.ONE_THOUSAND, 1);
        int countBefore = cashStorage.getBanknoteCount(Denomination.ONE_THOUSAND);
        AccountDto account = AccountDto.builder()
                .id(1L)
                .userId(1L)
                .balance(10000)
                .currency("RUB")
                .build();
        when(routingClient.getMyAccount()).thenReturn(account);
        when(routingClient.deposit(eq(1L), eq(1000L), anyString()))
                .thenReturn(OperationResponse.builder()
                        .success(true)
                        .balance(10000)
                        .message("ok")
                        .transactionId(2L)
                        .status("PENDING_CONFIRMATION")
                        .build());

        atmBusinessService.deposit(banknotes, false);

        verify(routingClient).getMyAccount();
        verify(routingClient).deposit(eq(1L), eq(1000L), anyString());
        assertThat(cashStorage.getBanknoteCount(Denomination.ONE_THOUSAND)).isEqualTo(countBefore + 1);
    }
}

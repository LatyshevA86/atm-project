package ru.otus.atmservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.otus.atm.ATM;
import ru.otus.atm.Denomination;
import ru.otus.atmservice.client.RoutingClient;
import ru.otus.atmservice.repository.AtmOperationRepository;
import ru.otus.atmservice.storage.JdbcCashStorage;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationResponse;

@ExtendWith(MockitoExtension.class)
class AtmBusinessServiceTest {

    @Mock
    private ATM atm;

    @Mock
    private JdbcCashStorage cashStorage;

    @Mock
    private RoutingClient routingClient;

    @Mock
    private AtmOperationRepository operationRepository;

    private AtmBusinessService atmBusinessService;

    @BeforeEach
    void setUp() {
        atmBusinessService = new AtmBusinessService(
                atm, cashStorage, routingClient, operationRepository, new ObjectMapper());
    }

    @Test
    void adminWithdrawShouldNotCallRouting() {
        Map<Denomination, Integer> banknotes = Map.of(Denomination.ONE_THOUSAND, 2);
        when(atm.withdraw(2000)).thenReturn(banknotes);

        atmBusinessService.withdraw(2000, true);

        verify(routingClient, never()).getMyAccount();
        verify(routingClient, never()).withdraw(anyLong(), anyLong());
        verify(operationRepository).save(any());
    }

    @Test
    void userWithdrawShouldCallRouting() {
        Map<Denomination, Integer> banknotes = Map.of(Denomination.ONE_THOUSAND, 2);
        AccountDto account = AccountDto.builder()
                .id(1L)
                .userId(1L)
                .balance(10000)
                .currency("RUB")
                .build();
        when(routingClient.getMyAccount()).thenReturn(account);
        when(atm.withdraw(2000)).thenReturn(banknotes);
        when(routingClient.withdraw(1L, 2000))
                .thenReturn(OperationResponse.builder()
                        .success(true)
                        .balance(8000)
                        .message("ok")
                        .build());

        var result = atmBusinessService.withdraw(2000, false);

        verify(routingClient).getMyAccount();
        verify(routingClient).withdraw(1L, 2000);
        assertThat(result.accountBalance()).isEqualTo(8000);
    }

    @Test
    void adminDepositShouldNotCallRouting() {
        Map<Denomination, Integer> banknotes = new EnumMap<>(Denomination.class);
        banknotes.put(Denomination.ONE_THOUSAND, 1);

        atmBusinessService.deposit(banknotes, true);

        verify(routingClient, never()).getMyAccount();
        verify(routingClient, never()).deposit(anyLong(), anyLong());
        verify(atm).deposit(banknotes);
        verify(operationRepository).save(any());
    }

    @Test
    void userDepositShouldCallRouting() {
        Map<Denomination, Integer> banknotes = new EnumMap<>(Denomination.class);
        banknotes.put(Denomination.ONE_THOUSAND, 1);
        AccountDto account = AccountDto.builder()
                .id(1L)
                .userId(1L)
                .balance(10000)
                .currency("RUB")
                .build();
        when(routingClient.getMyAccount()).thenReturn(account);
        when(routingClient.deposit(1L, 1000))
                .thenReturn(OperationResponse.builder()
                        .success(true)
                        .balance(11000)
                        .message("ok")
                        .build());

        atmBusinessService.deposit(banknotes, false);

        verify(routingClient).getMyAccount();
        verify(routingClient).deposit(1L, 1000);
        verify(atm).deposit(banknotes);
    }
}

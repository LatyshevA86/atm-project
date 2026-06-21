package ru.otus.atmservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import ru.otus.atm.ATM;
import ru.otus.atm.ATMImpl;
import ru.otus.atm.strategy.MinBanknotesWithdrawStrategy;
import ru.otus.atmservice.storage.JdbcCashStorage;

@Configuration
public class AtmConfig {

    @Bean
    public ATM atm(JdbcCashStorage cashStorage) {
        return new ATMImpl(cashStorage, new MinBanknotesWithdrawStrategy());
    }

    @Bean
    public RestClient authRestClient(@Value("${auth.url}") String authUrl) {
        return RestClient.builder().baseUrl(authUrl).build();
    }

    @Bean
    public RestClient routingRestClient(@Value("${routing.url}") String routingUrl) {
        return RestClient.builder().baseUrl(routingUrl).build();
    }
}

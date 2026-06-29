package ru.otus.atmservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import ru.otus.atm.ATM;
import ru.otus.atm.ATMImpl;
import ru.otus.atm.strategy.MinBanknotesWithdrawStrategy;
import ru.otus.atmservice.config.properties.ApplicationProperties;
import ru.otus.atmservice.storage.JdbcCashStorage;

@Configuration
public class AtmConfig {

    @Bean
    public ATM atm(JdbcCashStorage cashStorage) {
        return new ATMImpl(cashStorage, new MinBanknotesWithdrawStrategy());
    }

    @Bean
    public RestClient authRestClient(ApplicationProperties properties) {
        String authBaseUrl = properties.integration().auth().baseUrl();
        return RestClient.builder()
            .baseUrl(authBaseUrl)
            .build();
    }

    @Bean
    public RestClient routingRestClient(ApplicationProperties properties) {
        String routingBaseUrl = properties.integration().routing().baseUrl();
        return RestClient.builder()
            .baseUrl(routingBaseUrl)
            .build();
    }
}

package ru.otus.atmservice.config;

import java.net.http.HttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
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
                .requestFactory(jdkHttp1RequestFactory())
                .baseUrl(authBaseUrl)
                .build();
    }

    @Bean
    public RestClient routingRestClient(ApplicationProperties properties) {
        String routingBaseUrl = properties.integration().routing().baseUrl();
        return RestClient.builder()
                .requestFactory(jdkHttp1RequestFactory())
                .baseUrl(routingBaseUrl)
                .build();
    }

    private static JdkClientHttpRequestFactory jdkHttp1RequestFactory() {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();
        return new JdkClientHttpRequestFactory(httpClient);
    }
}

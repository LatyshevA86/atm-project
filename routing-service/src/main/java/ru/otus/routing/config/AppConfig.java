package ru.otus.routing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AppConfig {

    @Bean
    public RestClient bankRestClient(
            @Value("${bank.url}") String bankUrl, @Value("${bank.internal-token}") String internalToken) {
        return RestClient.builder()
                .baseUrl(bankUrl)
                .defaultHeader("X-Internal-Token", internalToken)
                .build();
    }
}

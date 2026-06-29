package ru.otus.routing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import ru.otus.routing.config.properties.ApplicationProperties;
import ru.otus.routing.constants.HttpHeaderConstants;

@Configuration
public class AppConfig {

    @Bean
    public RestClient bankRestClient(ApplicationProperties properties) {
        var bank = properties.integration().bank();
        return RestClient.builder()
                .baseUrl(bank.baseUrl())
                .defaultHeader(HttpHeaderConstants.INTERNAL_TOKEN, bank.internalToken())
                .build();
    }
}

package ru.otus.routing.config;

import java.net.http.HttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import ru.otus.routing.config.properties.ApplicationProperties;
import ru.otus.routing.constants.HttpHeaderConstants;

@Configuration
public class AppConfig {

    @Bean
    public RestClient bankRestClient(ApplicationProperties properties) {
        var bank = properties.integration().bank();
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();
        return RestClient.builder()
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .baseUrl(bank.baseUrl())
                .defaultHeader(HttpHeaderConstants.INTERNAL_TOKEN, bank.internalToken())
                .build();
    }
}

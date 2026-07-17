package ru.otus.atmservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import ru.otus.atmservice.config.properties.ApplicationProperties;
import ru.otus.atmservice.config.properties.RetryProperties;
import ru.otus.atmservice.constants.RetryHttpStatusConstants;

@Configuration
public class RestClientRetryConfig {

    @Bean
    public RetryTemplate retryTemplate(ApplicationProperties properties) {
        RetryProperties retry = properties.retry();
        return RetryTemplate.builder()
                .maxAttempts(retry.maxAttempts())
                .exponentialBackoff(
                        retry.initialInterval().toMillis(),
                        retry.multiplier(),
                        retry.maxInterval().toMillis())
                .retryOn(RestClientRetryConfig::isRetryable)
                .build();
    }

    private static boolean isRetryable(Throwable throwable) {
        if (throwable instanceof ResourceAccessException) {
            return true;
        }
        if (throwable instanceof RestClientResponseException exception) {
            return RetryHttpStatusConstants.retryableStatuses().contains(exception.getStatusCode().value());
        }
        return false;
    }
}

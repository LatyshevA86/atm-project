package ru.otus.atmservice.constants;

import lombok.experimental.UtilityClass;
import org.springframework.http.HttpStatus;

import java.util.Set;

@UtilityClass
public final class RetryHttpStatusConstants {

    public static Set<Integer> retryableStatuses() {
        return Set.of(
                HttpStatus.BAD_GATEWAY.value(),
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                HttpStatus.GATEWAY_TIMEOUT.value(),
                HttpStatus.INSUFFICIENT_STORAGE.value(),
                HttpStatus.BANDWIDTH_LIMIT_EXCEEDED.value(),
                HttpStatus.NOT_EXTENDED.value());
    }
}

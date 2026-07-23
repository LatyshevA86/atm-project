package ru.otus.routing.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;

import java.nio.charset.StandardCharsets;

@RestControllerAdvice
public class RestClientExceptionHandler {

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<String> handleRestClientResponseException(RestClientResponseException ex) {
        String body = ex.getResponseBodyAsString(StandardCharsets.UTF_8);
        if (body.isBlank()) {
            body = ex.getStatusText();
        }
        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }
}

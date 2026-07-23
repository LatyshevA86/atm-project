package ru.otus.atmservice.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.otus.atm.exception.ATMException;

import static ru.otus.atmservice.constants.AtmMessageConstants.SERIALIZATION_ERROR;

@Slf4j
@Component
@RequiredArgsConstructor
public class JsonUtils {

    private final ObjectMapper objectMapper;

    public String writeValueAsString(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            log.error("Serialization error {} with value {}", ex.getMessage(), value);
            throw new ATMException(SERIALIZATION_ERROR);
        }
    }

    public JsonNode readValueWithException(String json) throws JsonProcessingException {
        return objectMapper.readTree(json);
    }
}

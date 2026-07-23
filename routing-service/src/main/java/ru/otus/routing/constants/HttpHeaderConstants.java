package ru.otus.routing.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class HttpHeaderConstants {

    public static final String INTERNAL_TOKEN = "X-Internal-Token";
    public static final String IDEMPOTENCY_KEY = "Idempotency-Key";
}

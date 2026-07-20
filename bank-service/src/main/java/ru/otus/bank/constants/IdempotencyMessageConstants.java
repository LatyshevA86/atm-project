package ru.otus.bank.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class IdempotencyMessageConstants {

    public static final String KEY_CONFLICT = "Idempotency key conflict";
    public static final String KEY_REQUIRED = "Idempotency-Key is required";
}

package ru.otus.atmservice.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class OutboxErrorReasonConstants {

    public static final String CASH_OPERATION_FAILED = "Cash operation failed after pending bank transaction";
}

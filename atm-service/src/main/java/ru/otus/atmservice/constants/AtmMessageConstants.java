package ru.otus.atmservice.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class AtmMessageConstants {

    public static final String DEPOSIT_AMOUNT_MUST_BE_POSITIVE = "Сумма внесения должна быть положительной";
    public static final String DEPOSIT_SUCCESS = "Внесение успешно";
    public static final String BANKNOTES_SERIALIZATION_ERROR = "Ошибка сериализации банкнот";
    public static final String SERIALIZATION_ERROR = "Ошибка сериализации";
}

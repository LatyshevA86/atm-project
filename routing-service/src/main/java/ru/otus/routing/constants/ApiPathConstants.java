package ru.otus.routing.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class ApiPathConstants {

    public static final String API_BASE = "/api";
    public static final String ACCOUNTS_ME = "/accounts/me";
    public static final String ACCOUNTS_BY_USER = "/accounts/users/{userId}";
    public static final String OPERATIONS_WITHDRAW = "/operations/withdraw";
    public static final String OPERATIONS_DEPOSIT = "/operations/deposit";
}

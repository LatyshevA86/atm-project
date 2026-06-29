package ru.otus.bank.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class ApiPathConstants {

    public static final String ACCOUNTS_BASE = "/api/accounts";
    public static final String BY_ACCOUNT_ID = "/{accountId}";
    public static final String BY_USER_ID = "/users/{userId}";
    public static final String DEBIT = "/{accountId}/debit";
    public static final String CREDIT = "/{accountId}/credit";
    public static final String TRANSACTIONS = "/{accountId}/transactions";
}

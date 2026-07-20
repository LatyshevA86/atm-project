package ru.otus.bank.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class AccountMessageConstants {

    public static final String AMOUNT_MUST_BE_POSITIVE = "Amount must be positive";
    public static final String INSUFFICIENT_FUNDS = "Insufficient funds";
    public static final String DEBIT_PENDING_CONFIRMATION = "Debit pending confirmation";
    public static final String CREDIT_PENDING_CONFIRMATION = "Credit pending confirmation";
    public static final String ACCOUNT_NOT_FOUND = "Account not found";
    public static final String ACCOUNT_ALREADY_EXISTS = "Account already exists";
}

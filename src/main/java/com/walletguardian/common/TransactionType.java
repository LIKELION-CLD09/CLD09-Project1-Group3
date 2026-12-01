package com.walletguardian.common;

public enum TransactionType {
    INCOME, EXPENSE, TRANSFER_IN, TRANSFER_OUT;

    public boolean supportsCategory() {
        return this == INCOME || this == EXPENSE;
    }
}

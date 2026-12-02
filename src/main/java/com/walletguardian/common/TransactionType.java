package com.walletguardian.common;

public enum TransactionType {
    INCOME("수입"), EXPENSE("지출"), TRANSFER_IN("송금 입금"), TRANSFER_OUT("송금 출금");

    private final String displayName;

    TransactionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean supportsCategory() {
        return this == INCOME || this == EXPENSE;
    }
}

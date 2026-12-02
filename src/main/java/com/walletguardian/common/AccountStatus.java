package com.walletguardian.common;

public enum AccountStatus {
    ACTIVE("정상 사용"), INACTIVE("비활성"), DELETED("연결 해제");

    private final String displayName;

    AccountStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

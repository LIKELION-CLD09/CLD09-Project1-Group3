package com.walletguardian.common;

public class MemberOperationConflictException extends RuntimeException {
    public MemberOperationConflictException(String message) {
        super(message);
    }
    public MemberOperationConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}


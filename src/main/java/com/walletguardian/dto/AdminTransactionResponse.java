package com.walletguardian.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AdminTransactionResponse {
    private final Long transactionId;
    private final Long accountId;
    private final Long categoryId;
    private final Long transferId;
    private final String transactionType;
    private final BigDecimal amount;
    private final String memo;
    private final LocalDateTime transactionAt;
    private final Boolean isFixed;
    private final String sender;
    private final String getter;

    // 거래 번호 반환
    public Long getId(){
        return transactionId;
    }

    // 거래 시간 반환
    public LocalDateTime getTime(){
        return transactionAt;
    }
}
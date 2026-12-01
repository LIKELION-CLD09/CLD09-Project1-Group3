package com.walletguardian.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferForm {
    private Long fromAccountId;
    private String toAccountNumber;
    private BigDecimal amount;
    private String memo;
}

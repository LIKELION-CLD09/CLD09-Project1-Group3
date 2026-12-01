package com.walletguardian.dto;

import com.walletguardian.domain.Transaction;
import com.walletguardian.domain.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TransactionView {
    private final Long transactionId;
    private final Long accountId;
    private final Long categoryId;
    private final Long transferId;
    private final TransactionType transactionType;
    private final BigDecimal amount;
    private final String memo;
    private final LocalDateTime transactionAt;
    private final boolean fixed;

    public static TransactionView from(Transaction transaction) {
        return new TransactionView(transaction.getTransactionId(),
                transaction.getAccount().getAccountId(), transaction.getCategoryId(),
                transaction.getTransferId(), transaction.getTransactionType(),
                transaction.getAmount(), transaction.getMemo(),
                transaction.getTransactionAt(), transaction.isFixed());
    }

    public String amountText() {
        // 기존 소수 금액은 반올림
        return amount.stripTrailingZeros().toPlainString();
    }

    public boolean categoryEditable() {
        return transactionType.supportsCategory();
    }
}


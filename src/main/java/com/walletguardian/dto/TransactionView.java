package com.walletguardian.dto;

import com.walletguardian.domain.Transaction;
import com.walletguardian.common.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TransactionView {
    private final Long transactionId;
    private final Long accountId;
    private final String accountNumber;
    private final String accountName;
    private final Long categoryId;
    private final Long transferId;
    private final TransactionType transactionType;
    private final BigDecimal amount;
    private final String memo;
    private final LocalDateTime transactionAt;
    private final boolean fixed;

    public static TransactionView from(Transaction transaction) {
        return new TransactionView(transaction.getTransactionId(),
                transaction.getAccount().getAccountId(), transaction.getAccount().getAccountNumber(),
                transaction.getAccount().getAccountName(), transaction.getCategoryId(),
                (transaction.getTransfer() == null ? null : transaction.getTransfer().getTransferId()), transaction.getTransactionType(),
                transaction.getAmount(), transaction.getMemo(),
                transaction.getTransactionAt(), Boolean.TRUE.equals(transaction.getIsFixed()));
    }

    public String amountText() {
        // 불필요한 소수점만 제거하며 금액을 반올림하지 않는다.
        return amount.stripTrailingZeros().toPlainString();
    }

    public boolean categoryEditable() {
        return transactionType.supportsCategory();
    }
}


package com.walletguardian.domain;

import com.walletguardian.common.TransactionType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// 기존 거래만 조회
// 쓰기는 Repository에서 category_id 또는 memo만 갱신
@Entity
@Table(name = "transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "category_id")
    private Long categoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfer_id")
    private Transfer transfer;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", length = 20, nullable = false)
    private TransactionType transactionType;

    @Column(name = "amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "memo", length = 255)
    private String memo;

    @Column(name = "transaction_at", nullable = false)
    private LocalDateTime transactionAt;

    @Column(name = "is_fixed", nullable = false)
    private Boolean isFixed;

    public Transaction(Account account, Transfer transfer, TransactionType transactionType, BigDecimal amount, String memo) {
        this.account = account;
        this.categoryId = null;
        this.transfer = transfer;
        this.transactionType = transactionType;
        this.amount = amount;
        this.memo = memo;
        this.transactionAt = LocalDateTime.now();
        this.isFixed = false;
    }
}

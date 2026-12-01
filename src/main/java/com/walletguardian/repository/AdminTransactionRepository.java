package com.walletguardian.repository;

import com.walletguardian.domain.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface AdminTransactionRepository extends JpaRepository<Transaction, Long> {
    // 회원별 입출금 내역 조회
    @Query(
            value = """
                    SELECT
                        t.transaction_id AS transactionId,
                        t.account_id AS accountId,
                        t.category_id AS categoryId,
                        t.transfer_id AS transferId,
                        t.transaction_type AS transactionType,
                        t.amount AS amount,
                        t.memo AS memo,
                        t.transaction_at AS transactionAt,
                        CASE WHEN t.is_fixed THEN 1 ELSE 0 END AS fixedValue
                    FROM transactions t
                    JOIN accounts a ON t.account_id = a.account_id
                    WHERE (:userId IS NULL OR a.user_id = :userId)
                    AND (:startAt IS NULL OR t.transaction_at >= :startAt)
                    AND (:endAt IS NULL OR t.transaction_at < :endAt)
                    ORDER BY t.transaction_at DESC, t.transaction_id DESC
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM transactions t
                    JOIN accounts a ON t.account_id = a.account_id
                    WHERE (:userId IS NULL OR a.user_id = :userId)
                    AND (:startAt IS NULL OR t.transaction_at >= :startAt)
                    AND (:endAt IS NULL OR t.transaction_at < :endAt)
                    """,
            nativeQuery = true
    )
    Page<TransactionView> findTransactions(
            @Param("userId") Long userId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt,
            Pageable pageable
    );

    // 조회 결과 매핑
    interface TransactionView {
        Long getTransactionId();
        Long getAccountId();
        Long getCategoryId();
        Long getTransferId();
        String getTransactionType();
        BigDecimal getAmount();
        String getMemo();
        LocalDateTime getTransactionAt();
        Integer getFixedValue();
    }
}

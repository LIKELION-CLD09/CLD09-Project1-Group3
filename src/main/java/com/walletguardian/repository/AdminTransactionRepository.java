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
    // 회원 ID별 입출금 내역 조회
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
                        CASE WHEN t.is_fixed THEN 1 ELSE 0 END AS fixedValue,
                        COALESCE(s.login_id,
                            CASE WHEN t.transaction_type IN ('EXPENSE', 'TRANSFER_OUT')
                                THEN u.login_id ELSE '-' END) AS sender,
                        COALESCE(r.login_id,
                            CASE WHEN t.transaction_type IN ('INCOME', 'TRANSFER_IN')
                                THEN u.login_id ELSE '-' END) AS recipient
                    FROM transactions t
                    JOIN accounts a ON t.account_id = a.account_id
                    JOIN users u ON a.user_id = u.user_id
                    LEFT JOIN transfers tr ON t.transfer_id = tr.transfer_id
                    LEFT JOIN accounts fa ON tr.from_account_id = fa.account_id
                    LEFT JOIN accounts ta ON tr.to_account_id = ta.account_id
                    LEFT JOIN users s ON fa.user_id = s.user_id
                    LEFT JOIN users r ON ta.user_id = r.user_id
                    WHERE (:loginId IS NULL OR u.login_id = :loginId)
                    AND (:startAt IS NULL OR t.transaction_at >= :startAt)
                    AND (:endAt IS NULL OR t.transaction_at < :endAt)
                    ORDER BY t.transaction_at DESC, t.transaction_id DESC
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM transactions t
                    JOIN accounts a ON t.account_id = a.account_id
                    JOIN users u ON a.user_id = u.user_id
                    WHERE (:loginId IS NULL OR u.login_id = :loginId)
                    AND (:startAt IS NULL OR t.transaction_at >= :startAt)
                    AND (:endAt IS NULL OR t.transaction_at < :endAt)
                    """,
            nativeQuery = true
    )
    Page<TransactionView> findTransactions(
            @Param("loginId") String loginId,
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
        String getSender();
        String getRecipient();
    }
}
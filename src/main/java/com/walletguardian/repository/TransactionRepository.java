package com.walletguardian.repository;

import com.walletguardian.domain.Transaction;
import com.walletguardian.common.TransactionType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    boolean existsByCategoryId(Long categoryId);

    @Query("""
        select t from Transaction t join fetch t.account a
        where t.transactionId = :id and a.user.userId = :userId
        """)
    Optional<Transaction> findOwned(@Param("id") Long id, @Param("userId") Long userId);

    @Query("""
        select t from Transaction t join fetch t.account a
        where a.user.userId = :userId
          and t.transactionAt >= :start and t.transactionAt < :end
          and (:accountId is null or a.accountId = :accountId)
          and (:categoryId is null or t.categoryId = :categoryId)
          and (:type is null or t.transactionType = :type)
        order by t.transactionAt desc, t.transactionId desc
        """)
    Slice<Transaction> findOwnedInRange(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
            @Param("accountId") Long accountId, @Param("categoryId") Long categoryId,
            @Param("type") TransactionType type, Pageable pageable);

    @Query("""
        select t from Transaction t join fetch t.account a
        where a.user.userId = :userId
          and t.transactionAt >= :start and t.transactionAt < :end
        order by t.transactionAt, t.transactionId
        """)
    List<Transaction> findOwnedForCalendar(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Transaction t set t.categoryId = :categoryId
        where t.transactionId = :id
          and t.account.accountId in (select a.accountId from Account a where a.user.userId = :userId)
        """)
    int updateOwnedCategory(@Param("id") Long id, @Param("userId") Long userId,
                            @Param("categoryId") Long categoryId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Transaction t set t.memo = :memo
        where t.transactionId = :id
          and t.account.accountId in (select a.accountId from Account a where a.user.userId = :userId)
        """)
    int updateOwnedMemo(@Param("id") Long id, @Param("userId") Long userId,
                        @Param("memo") String memo);
}

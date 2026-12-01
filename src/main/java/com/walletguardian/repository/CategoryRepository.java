package com.walletguardian.repository;

import com.walletguardian.domain.Category;
import com.walletguardian.common.TransactionType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends Repository<Category, Long> {
    Category saveAndFlush(Category category);

    List<Category> findByUserIdOrderByTransactionTypeAscCategoryNameAscCategoryIdAsc(Long userId);

    boolean existsByUserIdAndTransactionTypeAndCategoryName(
            Long userId, TransactionType transactionType, String categoryName);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        delete from Category c where c.categoryId = :categoryId and c.userId = :userId
          and not exists (select t.transactionId from Transaction t where t.categoryId = c.categoryId)
        """)
    int deleteOwnedUnused(@Param("categoryId") Long categoryId,
                          @Param("userId") Long userId);

    Optional<Category> findByCategoryIdAndUserId(Long categoryId, Long userId);

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query(
            "select c from Category c where c.categoryId = :categoryId and c.userId = :userId")
    Optional<Category> findOwnedForUpdate(
            @Param("categoryId") Long categoryId,
            @Param("userId") Long userId);

    List<Category> findByUserIdAndTransactionTypeOrderByCategoryNameAscCategoryIdAsc(
            Long userId, TransactionType transactionType);
}


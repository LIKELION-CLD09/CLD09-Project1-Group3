package com.walletguardian.repository;

import com.walletguardian.domain.Account;
import com.walletguardian.domain.AccountStatus;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends Repository<Account, Long> {
    List<Account> findByUserIdAndStatusOrderByAccountIdAsc(Long userId, AccountStatus status);
    Optional<Account> findByAccountIdAndUserId(Long accountId, Long userId);

    @Query("select sum(a.balance) from Account a where a.userId = :userId and a.status = :status")
    BigDecimal sumOwnedBalance(@Param("userId") Long userId, @Param("status") AccountStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Account a set a.accountName = :name
        where a.accountId = :id and a.userId = :userId and a.status = :active
        """)
    int updateOwnedActiveName(@Param("id") Long id, @Param("userId") Long userId,
                             @Param("name") String name, @Param("active") AccountStatus active);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Account a set a.status = :deleted
        where a.accountId = :id and a.userId = :userId and a.status = :active
        """)
    int disconnectOwnedActive(@Param("id") Long id, @Param("userId") Long userId,
                              @Param("active") AccountStatus active, @Param("deleted") AccountStatus deleted);
}

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByUserAndStatus(User user, AccountStatus status);
    Optional<Account> findByAccountNumberAndStatus(String accountNumber, AccountStatus status);
    boolean existsByAccountNumberAndStatus(String accountNumber, AccountStatus status);
}

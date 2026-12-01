package com.walletguardian.repository;

import com.walletguardian.common.AccountStatus;
import com.walletguardian.domain.Account;
import com.walletguardian.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByUserAndStatus(User user, AccountStatus status);
    Optional<Account> findByAccountNumberAndStatus(String accountNumber, AccountStatus status);
    boolean existsByAccountNumberAndStatus(String accountNumber, AccountStatus status);
}

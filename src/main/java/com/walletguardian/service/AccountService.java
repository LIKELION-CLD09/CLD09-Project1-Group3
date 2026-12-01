package com.walletguardian.service;

import com.walletguardian.common.AccountStatus;
import com.walletguardian.domain.Account;
import com.walletguardian.domain.User;
import com.walletguardian.repository.AccountRepository;
import com.walletguardian.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public List<Account> getActiveAccounts(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        return accountRepository.findByUserAndStatus(user, AccountStatus.ACTIVE);
    }

    @Transactional
    public void registerAccount(Long userId, String bankName, String accountNumber, String accountName, BigDecimal balance) {
        boolean hasBank = bankName != null && !bankName.isBlank();
        boolean hasNumber = accountNumber != null && !accountNumber.isBlank();

        if (!hasBank && !hasNumber) {
            return;
        }

        if (!hasBank || !hasNumber) {
            throw new IllegalArgumentException("계좌 등록 시 은행명과 계좌번호를 모두 입력해 주세요.");
        }

        String trimmedNumber = accountNumber.trim();
        if (accountRepository.existsByAccountNumberAndStatus(trimmedNumber, AccountStatus.ACTIVE)) {
            throw new IllegalArgumentException("이미 등록된 계좌번호입니다.");
        }

        if (balance != null && balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("초기 잔액은 0원 이상이어야 합니다.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));

        String trimmedName = (accountName != null && !accountName.isBlank()) ? accountName.trim() : null;
        Account account = new Account(user, bankName.trim(), trimmedNumber, trimmedName, balance);
        accountRepository.save(account);
    }

    @Transactional
    public void deleteAccount(Long userId, Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 계좌입니다."));

        if (!account.getUser().getUserId().equals(userId)) {
            throw new IllegalArgumentException("본인의 계좌만 삭제할 수 있습니다.");
        }

        account.deactivate();
    }
}

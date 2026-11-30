package com.walletguardian.service;

import com.walletguardian.common.MemberDataNotFoundException;
import com.walletguardian.common.MemberOperationConflictException;
import com.walletguardian.domain.Account;
import com.walletguardian.domain.AccountStatus;
import com.walletguardian.dto.AccountView;
import com.walletguardian.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {
    private final AccountRepository accounts;

    public List<AccountView> findAccounts(Long userId) {
        requireMember(userId);
        return accounts.findByUserIdAndStatusOrderByAccountIdAsc(userId, AccountStatus.ACTIVE)
                .stream().map(AccountView::from).toList();
    }

    public AccountView findAccount(Long userId, Long accountId) {
        return AccountView.from(owned(userId, accountId));
    }

    public BigDecimal totalAssets(Long userId) {
        requireMember(userId);
        BigDecimal total = accounts.sumOwnedBalance(userId, AccountStatus.ACTIVE);
        return total == null ? BigDecimal.ZERO : total;
    }

    @Transactional
    public void changeName(Long userId, Long accountId, String name) {
        requireActive(owned(userId, accountId));
        if (name != null && name.codePointCount(0, name.length()) > 50) {
            throw new IllegalArgumentException("계좌 별칭은 50자 이하여야 합니다.");
        }
        if (accounts.updateOwnedActiveName(accountId, userId, name, AccountStatus.ACTIVE) != 1) {
            throw new MemberOperationConflictException("계좌 상태가 변경되었습니다. 다시 조회해 주세요.");
        }
    }

    @Transactional
    public void disconnect(Long userId, Long accountId) {
        requireActive(owned(userId, accountId));
        if (accounts.disconnectOwnedActive(accountId, userId, AccountStatus.ACTIVE, AccountStatus.DELETED) != 1) {
            throw new MemberOperationConflictException("계좌 상태가 변경되었습니다. 다시 조회해 주세요.");
        }
    }

    private Account owned(Long userId, Long id) {
        requireMember(userId);
        if (id == null || id <= 0) throw new MemberDataNotFoundException();
        return accounts.findByAccountIdAndUserId(id, userId).orElseThrow(MemberDataNotFoundException::new);
    }
    private void requireActive(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new MemberOperationConflictException("ACTIVE 상태의 계좌만 별칭 변경 또는 연결 해제가 가능합니다.");
        }
    }
    private void requireMember(Long userId) {
        if (userId == null || userId <= 0) throw new IllegalArgumentException("인증된 회원 식별 정보가 필요합니다.");
    }
}


package com.walletguardian.dto;

import com.walletguardian.domain.Account;
import com.walletguardian.common.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class AccountView {
    private final Long accountId;
    private final String bankName;
    private final String accountNumber;
    private final String accountName;
    private final BigDecimal balance;
    private final AccountStatus status;

    public static AccountView from(Account account) {
        return new AccountView(account.getAccountId(), account.getBankName(), account.getAccountNumber(),
                account.getAccountName(), account.getBalance(), account.getStatus());
    }
    public String balanceText() {
        return balance.stripTrailingZeros().toPlainString();
    }
    public boolean editable() {
        return status == AccountStatus.ACTIVE;
    }
}


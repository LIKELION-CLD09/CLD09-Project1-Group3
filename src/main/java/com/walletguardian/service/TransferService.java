package com.walletguardian.service;

import com.walletguardian.common.AccountStatus;
import com.walletguardian.common.TransactionType;
import com.walletguardian.common.TransferStatus;
import com.walletguardian.domain.Account;
import com.walletguardian.domain.Transaction;
import com.walletguardian.domain.Transfer;
import com.walletguardian.dto.TransferForm;
import com.walletguardian.repository.AccountRepository;
import com.walletguardian.repository.TransactionRepository;
import com.walletguardian.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public void executeTransfer(Long userId, TransferForm form) {
        if (form.getFromAccountId() == null) {
            throw new IllegalArgumentException("출금할 계좌를 선택해 주세요.");
        }
        if (form.getToAccountNumber() == null || form.getToAccountNumber().isBlank()) {
            throw new IllegalArgumentException("받는 계좌번호를 입력해 주세요.");
        }
        if (form.getAmount() == null || form.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("송금 금액은 1원 이상이어야 합니다.");
        }

        Account fromAccount = accountRepository.findById(form.getFromAccountId())
                .orElseThrow(() -> new IllegalArgumentException("출금 계좌를 찾을 수 없습니다."));

        if (!fromAccount.getUser().getUserId().equals(userId) || fromAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("유효하지 않은 출금 계좌입니다.");
        }

        Account toAccount = accountRepository.findByAccountNumberAndStatus(form.getToAccountNumber().trim(), AccountStatus.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 계좌번호입니다."));

        if (fromAccount.getAccountId().equals(toAccount.getAccountId())) {
            throw new IllegalArgumentException("동일한 계좌로는 송금할 수 없습니다.");
        }

        String memo = (form.getMemo() != null && !form.getMemo().isBlank()) ? form.getMemo().trim() : null;

        fromAccount.withdraw(form.getAmount());
        toAccount.deposit(form.getAmount());

        Transfer transfer = new Transfer(fromAccount, toAccount, form.getAmount(), memo, TransferStatus.COMPLETED);
        transferRepository.save(transfer);

        Transaction outTx = new Transaction(fromAccount, transfer, TransactionType.TRANSFER_OUT, form.getAmount(), memo);
        Transaction inTx = new Transaction(toAccount, transfer, TransactionType.TRANSFER_IN, form.getAmount(), memo);
        transactionRepository.save(outTx);
        transactionRepository.save(inTx);
    }
}

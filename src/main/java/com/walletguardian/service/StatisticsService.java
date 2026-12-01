package com.walletguardian.service;

import com.walletguardian.common.TransactionType;
import com.walletguardian.dto.StatisticsView;
import com.walletguardian.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {
    private final AccountService accounts;
    private final TransactionRepository transactions;

    public StatisticsView findMonth(Long userId, YearMonth month) {
        BigDecimal assets = accounts.totalAssets(userId);
        YearMonth selected = month == null ? YearMonth.now(TransactionService.SERVICE_ZONE) : month;
        BigDecimal expense = BigDecimal.ZERO;
        BigDecimal fixed = BigDecimal.ZERO;
        for (var transaction : transactions.findOwnedForCalendar(userId, selected.atDay(1).atStartOfDay(),
                selected.plusMonths(1).atDay(1).atStartOfDay())) {
            if (transaction.getTransactionType() != TransactionType.EXPENSE) continue;
            expense = expense.add(transaction.getAmount());
            if (Boolean.TRUE.equals(transaction.getIsFixed())) fixed = fixed.add(transaction.getAmount());
        }
        int ratio = expense.signum() == 0 ? 0
                : fixed.multiply(BigDecimal.valueOf(100)).divide(expense, 0, RoundingMode.HALF_UP).intValueExact();
        return new StatisticsView(selected, assets, expense, fixed, ratio);
    }
}


package com.walletguardian.service;

import com.walletguardian.domain.TransactionType;
import com.walletguardian.dto.CalendarDay;
import com.walletguardian.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalendarService {
    private final TransactionRepository transactions;

    public List<CalendarDay> findMonth(Long userId, YearMonth month) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("인증된 회원 식별 정보가 필요합니다.");
        }
        YearMonth selected = month == null ? YearMonth.now(TransactionService.SERVICE_ZONE) : month;
        var income = new BigDecimal[selected.lengthOfMonth()];
        var expense = new BigDecimal[selected.lengthOfMonth()];
        java.util.Arrays.fill(income, BigDecimal.ZERO);
        java.util.Arrays.fill(expense, BigDecimal.ZERO);
        var rows = transactions.findOwnedForCalendar(userId, selected.atDay(1).atStartOfDay(),
                selected.plusMonths(1).atDay(1).atStartOfDay());
        for (var transaction : rows) {
            int day = transaction.getTransactionAt().getDayOfMonth() - 1;
            if (transaction.getTransactionType() == TransactionType.INCOME) {
                income[day] = income[day].add(transaction.getAmount());
            } else if (transaction.getTransactionType() == TransactionType.EXPENSE) {
                expense[day] = expense[day].add(transaction.getAmount());
            }
        }
        List<CalendarDay> result = new ArrayList<>();
        for (int day = 1; day <= selected.lengthOfMonth(); day++) {
            result.add(new CalendarDay(selected.atDay(day), income[day - 1], expense[day - 1]));
        }
        return List.copyOf(result);
    }
}


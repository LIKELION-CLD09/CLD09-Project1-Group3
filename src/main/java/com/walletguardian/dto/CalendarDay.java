package com.walletguardian.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CalendarDay {
    private final LocalDate date;
    private final BigDecimal incomeTotal;
    private final BigDecimal expenseTotal;

    public String incomeText() {
        return incomeTotal.stripTrailingZeros().toPlainString();
    }
    public String expenseText() {
        return expenseTotal.stripTrailingZeros().toPlainString();
    }
}


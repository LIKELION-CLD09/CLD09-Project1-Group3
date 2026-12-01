package com.walletguardian.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.YearMonth;

@Getter
@AllArgsConstructor
public class StatisticsView {
    private final YearMonth month;
    private final BigDecimal totalAssets;
    private final BigDecimal expenseTotal;
    private final BigDecimal fixedExpenseTotal;
    private final int ratio;

    public String assetsText() { return totalAssets.stripTrailingZeros().toPlainString(); }
    public String expenseText() { return expenseTotal.stripTrailingZeros().toPlainString(); }
    public String fixedExpenseText() { return fixedExpenseTotal.stripTrailingZeros().toPlainString(); }
}


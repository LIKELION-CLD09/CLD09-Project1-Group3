package com.walletguardian.dto;

import com.walletguardian.domain.Category;
import com.walletguardian.domain.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CategoryView {
    private final Long categoryId;
    private final String categoryName;
    private final TransactionType transactionType;

    public static CategoryView from(Category category) {
        return new CategoryView(category.getCategoryId(), category.getCategoryName(), category.getTransactionType());
    }
}


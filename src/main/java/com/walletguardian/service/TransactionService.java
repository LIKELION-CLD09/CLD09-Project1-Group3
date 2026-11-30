package com.walletguardian.service;

import com.walletguardian.common.MemberDataNotFoundException;
import com.walletguardian.domain.Transaction;
import com.walletguardian.domain.TransactionType;
import com.walletguardian.dto.CategoryOption;
import com.walletguardian.dto.TransactionView;
import com.walletguardian.repository.CategoryRepository;
import com.walletguardian.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransactionService {
    public static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");
    private final TransactionRepository transactions;
    private final CategoryRepository categories;

    public Slice<TransactionView> findTransactions(Long userId, YearMonth month, LocalDate date,
            Long accountId, Long categoryId, TransactionType type, int page) {
        requireMember(userId);
        if (page < 0) throw new IllegalArgumentException("페이지 번호는 0 이상이어야 합니다.");
        YearMonth selected = month == null ? YearMonth.now(SERVICE_ZONE) : month;
        LocalDate start = date == null ? selected.atDay(1) : date;
        LocalDate end = date == null ? selected.plusMonths(1).atDay(1) : date.plusDays(1);
        return transactions.findOwnedInRange(userId, start.atStartOfDay(), end.atStartOfDay(),
                accountId, categoryId, type, PageRequest.of(page, 50)).map(TransactionView::from);
    }

    public TransactionView findTransaction(Long userId, Long transactionId) {
        return TransactionView.from(owned(userId, transactionId));
    }

    public List<CategoryOption> categoryOptions(Long userId, Long transactionId) {
        Transaction transaction = owned(userId, transactionId);
        if (!transaction.getTransactionType().supportsCategory()) return List.of();
        return categories.findByUserIdAndTransactionTypeOrderByCategoryNameAscCategoryIdAsc(
                userId, transaction.getTransactionType()).stream()
                .map(category -> new CategoryOption(category.getCategoryId(), category.getCategoryName()))
                .toList();
    }

    @Transactional
    public void changeCategory(Long userId, Long transactionId, Long categoryId) {
        Transaction transaction = owned(userId, transactionId);
        if (!transaction.getTransactionType().supportsCategory()) {
            throw new IllegalArgumentException("송금 거래에는 카테고리를 지정하거나 변경할 수 없습니다.");
        }
        if (categoryId != null) {
            var category = categories.findByCategoryIdAndUserId(categoryId, userId)
                    .orElseThrow(MemberDataNotFoundException::new);
            if (category.getTransactionType() != transaction.getTransactionType()) {
                throw new IllegalArgumentException("거래와 카테고리의 거래 유형이 일치해야 합니다.");
            }
        }
        if (transactions.updateOwnedCategory(transactionId, userId, categoryId) != 1) {
            throw new MemberDataNotFoundException();
        }
    }

    @Transactional
    public void changeMemo(Long userId, Long transactionId, String memo) {
        owned(userId, transactionId);
        if (memo != null && memo.codePointCount(0, memo.length()) > 255) {
            throw new IllegalArgumentException("메모는 255자 이하여야 합니다.");
        }
        if (transactions.updateOwnedMemo(transactionId, userId, memo) != 1) {
            throw new MemberDataNotFoundException();
        }
    }

    private Transaction owned(Long userId, Long transactionId) {
        requireMember(userId);
        if (transactionId == null || transactionId <= 0) throw new MemberDataNotFoundException();
        return transactions.findOwned(transactionId, userId).orElseThrow(MemberDataNotFoundException::new);
    }

    private void requireMember(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("인증된 회원 식별 정보가 필요합니다.");
        }
    }
}


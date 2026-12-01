package com.walletguardian.service;

import com.walletguardian.common.*;
import com.walletguardian.domain.*;
import com.walletguardian.common.AccountStatus;
import com.walletguardian.common.TransactionType;
import com.walletguardian.dto.CategoryView;
import com.walletguardian.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
    public static final String IN_USE = "해당 카테고리를 사용 중인 거래 내역이 있어 삭제할 수 없습니다.";
    public static final String DUPLICATE = "같은 거래 유형에 동일한 이름의 카테고리가 이미 있습니다.";
    private final CategoryRepository categories;
    private final TransactionRepository transactions;

    public List<CategoryView> findCategories(Long userId, TransactionType type) {
        requireMember(userId);
        if (type != null) requireType(type);
        var rows = type == null ? categories.findByUserIdOrderByTransactionTypeAscCategoryNameAscCategoryIdAsc(userId)
                : categories.findByUserIdAndTransactionTypeOrderByCategoryNameAscCategoryIdAsc(userId, type);
        return rows.stream().map(CategoryView::from).toList();
    }

    @Transactional
    public Long create(Long userId, String name, TransactionType type) {
        requireMember(userId);
        requireType(type);
        String normalized = trimSpaces(name);
        if (normalized.isEmpty() || normalized.codePointCount(0, normalized.length()) > 50) {
            throw new IllegalArgumentException("카테고리 이름은 앞뒤 공백을 제외하고 1~50자여야 합니다.");
        }
        if (categories.existsByUserIdAndTransactionTypeAndCategoryName(userId, type, normalized)) {
            throw new MemberOperationConflictException(DUPLICATE);
        }
        try {
            return categories.saveAndFlush(new Category(userId, normalized, type,
                    LocalDateTime.now(TransactionService.SERVICE_ZONE))).getCategoryId();
        } catch (DataIntegrityViolationException exception) {
            if (constraint(exception, "uq_categories_user_type_name")) {
                throw new MemberOperationConflictException(DUPLICATE, exception);
            }
            throw exception;
        }
    }

    @Transactional
    public void delete(Long userId, Long categoryId) {
        requireMember(userId);
        // 삭제 중 같은 카테고리를 참조하는 거래가 추가되는 경우를 FK와 행 잠금으로 보호한다.
        categories.findOwnedForUpdate(categoryId, userId).orElseThrow(MemberDataNotFoundException::new);
        if (transactions.existsByCategoryId(categoryId)) throw new MemberOperationConflictException(IN_USE);
        try {
            if (categories.deleteOwnedUnused(categoryId, userId) != 1) {
                if (transactions.existsByCategoryId(categoryId)) throw new MemberOperationConflictException(IN_USE);
                throw new MemberDataNotFoundException();
            }
        } catch (DataIntegrityViolationException exception) {
            if (constraint(exception, "fk_transactions_category_id_categories")) {
                throw new MemberOperationConflictException(IN_USE, exception);
            }
            throw exception;
        }
    }

    private String trimSpaces(String name) {
        if (name == null) return "";
        int start = 0, end = name.length();
        while (start < end && space(name.codePointAt(start))) start += Character.charCount(name.codePointAt(start));
        while (start < end && space(name.codePointBefore(end))) end -= Character.charCount(name.codePointBefore(end));
        return name.substring(start, end);
    }
    private boolean space(int c) { return Character.isWhitespace(c) || Character.isSpaceChar(c); }
    private boolean constraint(Throwable exception, String name) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause.getMessage() != null && cause.getMessage().contains(name)) return true;
        }
        return false;
    }
    private void requireType(TransactionType type) {
        if (type == null || !type.supportsCategory()) throw new IllegalArgumentException("카테고리 유형은 INCOME 또는 EXPENSE여야 합니다.");
    }
    private void requireMember(Long userId) {
        if (userId == null || userId <= 0) throw new IllegalArgumentException("인증된 회원 식별 정보가 필요합니다.");
    }
}


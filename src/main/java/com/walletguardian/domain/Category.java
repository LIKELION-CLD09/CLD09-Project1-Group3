package com.walletguardian.domain;

import jakarta.persistence.*;
import com.walletguardian.common.TransactionType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 카테고리 생성,조회,삭제용 매핑
// 이름 및 유형 수정 기능은 없음
@Entity
@Table(name = "categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "category_name", nullable = false, length = 50)
    private String categoryName;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType transactionType;

    @Column(name = "created_at", nullable = false)
    private java.time.LocalDateTime createdAt;

    public Category(Long userId, String categoryName, TransactionType transactionType,
                    java.time.LocalDateTime createdAt) {
        this.userId = userId;
        this.categoryName = categoryName;
        this.transactionType = transactionType;
        this.createdAt = createdAt;
    }
}


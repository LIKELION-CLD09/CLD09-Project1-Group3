package com.walletguardian.service;

import com.walletguardian.common.ApiException;
import com.walletguardian.dto.AdminTransactionResponse;
import com.walletguardian.repository.AdminTransactionRepository;
import com.walletguardian.repository.AdminTransactionRepository.TransactionView;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminTransactionService {

    private final AdminTransactionRepository adminTransactionRepository;

    // 입출금 내역 조회 및 검색
    public Page<AdminTransactionResponse> findAll(String loginId, LocalDate date, int page, int size) {

        // 페이지 유효성 검증
        if (page < 0 || size < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "VALIDATION_ERROR",
                    "잘못된 페이지 요청입니다.");
        }

        // 로그인 아이디 검색 조건 설정
        if (loginId != null) {
            loginId = loginId.trim();

            if (loginId.isEmpty()) {
                loginId = null;
            }
        }

        // 날짜별 조회 범위 설정
        LocalDateTime startAt = null;
        LocalDateTime endAt = null;

        if (date != null) {
            startAt = date.atStartOfDay();
            endAt = date.plusDays(1).atStartOfDay();
        }

        return adminTransactionRepository.findTransactions(
                loginId,
                startAt,
                endAt,
                PageRequest.of(page, size)
        ).map(this::toResponse);
    }

    // 조회 결과를 DTO로 변환
    private AdminTransactionResponse toResponse(TransactionView transaction) {
        return new AdminTransactionResponse(
                transaction.getTransactionId(),
                transaction.getAccountId(),
                transaction.getCategoryId(),
                transaction.getTransferId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getMemo(),
                transaction.getTransactionAt(),
                transaction.getFixedValue() == 1,
                transaction.getSender(),
                transaction.getRecipient()
        );
    }
}
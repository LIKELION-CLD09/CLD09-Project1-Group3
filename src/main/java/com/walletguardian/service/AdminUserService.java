package com.walletguardian.service;

import com.walletguardian.common.ApiException;
import com.walletguardian.dto.UserSummaryResponse;
import com.walletguardian.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import com.walletguardian.domain.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserService {
    private final AdminUserRepository adminUserRepository;

    // 회원 목록 조회 및 검색
    public Page<UserSummaryResponse> findAll(String status, String keyword, int page, int size){
        if (status != null && status.isBlank()){
            status = null;
        }

        if (keyword != null && keyword.isBlank()){
            keyword = null;
        }

        if (status != null){
            validateStatus(status);
        }

        if (page < 0 || size < 1){
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "VALIDATION_ERROR",
                    "잘못된 페이지 요청입니다.");
        }

        return adminUserRepository.findUsers(status, keyword, PageRequest.of(page, size))
                .map(this::toResponse);
    }

    // 회원 상세 조회
    public UserSummaryResponse findById(Long userId){
        User user = findUser(userId);

        return toResponse(user);
    }

    // 회원 상태 변경
    @Transactional
    public void updateStatus(Long userId, String status){
        validateStatus(status);

        User user = findUser(userId);

        if (!"MEMBER".equals(String.valueOf(user.getRole()))){
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "관리자 상태는 변경할 수 없습니다.");
        }

        if (status.equals(String.valueOf(user.getStatus()))){
            return;
        }

        adminUserRepository.updateStatus(userId, status);
    }

    // 회원 존재 여부 확인
    private User findUser(Long userId){
        return adminUserRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "NOT_FOUND",
                        "회원을 찾을 수 없습니다."));
    }

    // 회원 상태 유효성 검증
    private void validateStatus(String status){
        if (!"ACTIVE".equals(status) && !"DORMANT".equals(status) && !"DELETED".equals(status)){
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "VALIDATION_ERROR",
                    "올바르지 않은 회원 상태입니다.");
        }
    }

    // Entity를 DTO로 변환
    private UserSummaryResponse toResponse(User user){
        return new UserSummaryResponse(
                user.getUserId(),
                user.getLoginId(),
                user.getNickname(),
                String.valueOf(user.getRole()),
                String.valueOf(user.getStatus()),
                user.getCreatedAt()
        );
    }
}

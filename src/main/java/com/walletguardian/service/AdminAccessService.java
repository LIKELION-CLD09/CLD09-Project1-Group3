package com.walletguardian.service;

import com.walletguardian.common.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import com.walletguardian.domain.User;
import com.walletguardian.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import com.walletguardian.domain.User;
import com.walletguardian.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAccessService {
    // 로그인 userrepository 비교해서 값 수정해야됌
    private final UserRepository userRepository;

    // 관리자 권한 확인
    public Long requireAdmin(Authentication authentication){
        // 로그인 여부 확인
        if (authentication == null
        || !authentication.isAuthenticated()
        || authentication instanceof AnonymousAuthenticationToken){
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "UNAUTHORIZED",
                    "로그인이 필요합니다."
            );
        }

        // 로그인한 회원 조회
        User user = userRepository.findByLoginId(authentication.getName())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "NOT_FOUND",
                        "회원을 찾을 수 없습니다."
                ));

        // 관리자 권한 및 활성 상태 확인
        if (!"ADMIN".equals(String.valueOf(user.getRole()))
        || !"ACTIVE".equals(String.valueOf(user.getStatus()))){
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "관리자 권한이 필요합니다."
            );
        }

        return user.getUserId();
    }
}

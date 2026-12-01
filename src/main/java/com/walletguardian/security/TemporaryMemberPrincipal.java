package com.walletguardian.security;

import com.walletguardian.dto.AuthenticatedMember;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import java.util.List;

// TODO(PR 전 삭제/교체): 기능 검증 전용 principal. 실제 인증 담당자의 principal로 교체한다.
public class TemporaryMemberPrincipal extends User implements AuthenticatedMember {
    private final Long userId;

    public TemporaryMemberPrincipal(Long userId, String loginId, String password, boolean active) {
        super(loginId, password, active, true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_MEMBER")));
        this.userId = userId;
    }

    @Override
    public Long userId() {
        return userId;
    }
}


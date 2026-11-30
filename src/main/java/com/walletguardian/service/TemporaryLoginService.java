package com.walletguardian.service;

import com.walletguardian.security.TemporaryMemberPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

// TODO(PR 전 삭제/교체): 사용자 승인으로 만든 로컬 기능 검증용 로그인 조회. DB를 변경하지 않는다.
@Service
@Profile("login")
@RequiredArgsConstructor
public class TemporaryLoginService implements UserDetailsService {
    private final JdbcTemplate jdbc;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var members = jdbc.query("""
                SELECT user_id, login_id, password, status, role
                FROM users WHERE login_id = ?
                """, (rs, row) -> new TemporaryMemberPrincipal(
                rs.getLong("user_id"), rs.getString("login_id"),
                rs.getString("password"),
                "ACTIVE".equals(rs.getString("status")) && "MEMBER".equals(rs.getString("role"))),
                username);
        if (members.isEmpty()) throw new UsernameNotFoundException("로그인 정보를 확인해 주세요.");
        return members.getFirst();
    }
}


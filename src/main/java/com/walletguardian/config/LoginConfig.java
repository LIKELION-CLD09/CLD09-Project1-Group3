package com.walletguardian.config;

import com.walletguardian.service.TemporaryLoginService;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

// TODO(PR 전 삭제/교체): 로컬 기능 검증용 세션 로그인. 실제 인증 코드와 병합하지 않는다.
@Configuration
@Profile("login")
public class LoginConfig {
    @Bean
    SecurityFilterChain temporaryLoginFilterChain(HttpSecurity http, TemporaryLoginService users) throws Exception {
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(temporaryPasswordEncoder());
        return http
                .authenticationProvider(provider)
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/", "/login", "/css/member.css", "/error").permitAll()
                        .requestMatchers("/member/**").hasRole("MEMBER")
                        .anyRequest().denyAll())
                .formLogin(login -> login.loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("loginId")
                        .defaultSuccessUrl("/member/calendar", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/"))
                .build();
    }

    // TODO(PR 전 삭제): 기존 평문 테스트 계정 호환 전용. 실제 비밀번호 저장 정책으로 사용하지 않는다.
    @Bean
    PasswordEncoder temporaryPasswordEncoder() {
        var bcrypt = new BCryptPasswordEncoder();
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return bcrypt.encode(rawPassword);
            }

            @Override
            public boolean matches(CharSequence rawPassword, String storedPassword) {
                if (rawPassword == null || storedPassword == null) return false;
                if (storedPassword.startsWith("{bcrypt}")) {
                    return bcrypt.matches(rawPassword, storedPassword.substring(8));
                }
                if (storedPassword.startsWith("$2")) {
                    return bcrypt.matches(rawPassword, storedPassword);
                }
                return MessageDigest.isEqual(rawPassword.toString().getBytes(StandardCharsets.UTF_8),
                        storedPassword.getBytes(StandardCharsets.UTF_8));
            }
        };
    }
}


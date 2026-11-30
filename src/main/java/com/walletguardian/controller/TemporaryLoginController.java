package com.walletguardian.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// TODO(PR 전 삭제/교체): 기능 검증용 첫 화면과 로그인 화면. 인증 처리는 Security가 담당한다.
@Controller
@Profile("login")
public class TemporaryLoginController {
    @GetMapping("/")
    public String home() {
        return "member/temporary-home";
    }

    @GetMapping("/login")
    public String login() {
        return "member/temporary-login";
    }
}


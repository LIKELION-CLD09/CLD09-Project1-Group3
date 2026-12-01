package com.walletguardian.controller;

import com.walletguardian.service.AdminAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final AdminAccessService adminAccessService;

    // 관리자 메인 페이지
    @GetMapping
    public String main(Authentication authentication){
        adminAccessService.requireAdmin(authentication);

        return "admin";
    }
}

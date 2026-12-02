package com.walletguardian.controller;

import com.walletguardian.service.AdminAccessService;
import com.walletguardian.service.AdminTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@RequestMapping({"/admin/transactions", "/monitoring"})
public class AdminTransactionController {
    private final AdminTransactionService adminTransactionService;
    private final AdminAccessService adminAccessService;

    // 입출금 내역 조회 및 검색
    @GetMapping
    public String list(Authentication authentication,
                       @RequestParam(required = false) String loginId,
                       @RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model){
        adminAccessService.requireAdmin(authentication);

        model.addAttribute("transactions", adminTransactionService.findAll(loginId, date, page, size));
        model.addAttribute("loginId", loginId);
        model.addAttribute("date", date);

        return "monitoring";
    }
}
package com.walletguardian.controller;

import com.walletguardian.security.CustomUserDetails;
import com.walletguardian.common.TransactionType;
import com.walletguardian.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.YearMonth;

@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberManagementController {
    private final AccountService accounts;
    private final CategoryService categories;
    private final StatisticsService statistics;

    @GetMapping("/accounts")
    public String accounts(Authentication authentication, Model model) {
        Long member = memberId(authentication);
        model.addAttribute("accounts", accounts.findAccounts(member));
        model.addAttribute("asset", accounts.totalAssets(member).stripTrailingZeros().toPlainString());
        return "asset";
    }

    @GetMapping("/accounts/{id}")
    public String account(Authentication authentication, @PathVariable Long id, Model model) {
        model.addAttribute("selectedAccount", accounts.findAccount(memberId(authentication), id));
        return "asset";
    }

    @PostMapping("/accounts/{id}/name")
    public String name(Authentication authentication, @PathVariable Long id, @RequestParam String accountName,
                       RedirectAttributes redirect) {
        accounts.changeName(memberId(authentication), id, accountName);
        redirect.addFlashAttribute("message", "계좌 별칭을 변경했습니다.");
        return "redirect:/member/accounts/" + id;
    }

    @PostMapping("/accounts/{id}/disconnect")
    public String disconnect(Authentication authentication, @PathVariable Long id, RedirectAttributes redirect) {
        accounts.disconnect(memberId(authentication), id);
        redirect.addFlashAttribute("message", "계좌 연결을 해제했습니다. 기존 잔액과 거래 내역은 보존됩니다.");
        return "redirect:/member/accounts/" + id;
    }

    @GetMapping("/categories")
    public String categories(Authentication authentication,
            @RequestParam(required = false) TransactionType type, Model model) {
        model.addAttribute("categories", categories.findCategories(memberId(authentication), type));
        model.addAttribute("type", type);
        model.addAttribute("manageCategories", true);
        return "category";
    }

    @PostMapping("/categories")
    public String createCategory(Authentication authentication, @RequestParam String categoryName,
            @RequestParam TransactionType transactionType, RedirectAttributes redirect) {
        categories.create(memberId(authentication), categoryName, transactionType);
        redirect.addFlashAttribute("message", "카테고리를 등록했습니다.");
        return "redirect:/member/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(Authentication authentication, @PathVariable Long id, RedirectAttributes redirect) {
        categories.delete(memberId(authentication), id);
        redirect.addFlashAttribute("message", "카테고리를 삭제했습니다.");
        return "redirect:/member/categories";
    }

    @GetMapping("/statistics")
    public String statistics(Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month, Model model) {
        model.addAttribute("statistics", statistics.findMonth(memberId(authentication), month));
        return "calculator";
    }

    private Long memberId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails member)
                || member.getUser().getUserId() == null || member.getUser().getUserId() <= 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "인증된 회원 ID 연동이 필요합니다.");
        }
        return member.getUser().getUserId();
    }
}


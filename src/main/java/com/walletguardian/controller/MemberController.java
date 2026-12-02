package com.walletguardian.controller;

import com.walletguardian.security.CustomUserDetails;
import com.walletguardian.common.TransactionType;
import com.walletguardian.service.CalendarService;
import com.walletguardian.service.CategoryService;
import com.walletguardian.service.AccountService;
import com.walletguardian.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.YearMonth;

@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {
    private final TransactionService transactions;
    private final CalendarService calendar;
    private final CategoryService categoryService;
    private final AccountService accounts;

    @GetMapping
    public String home() {
        return "redirect:/member/calendar";
    }

    @GetMapping("/calendar")
    public String calendar(Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month,
            Model model) {
        Long userId = memberId(authentication);
        YearMonth selected = month == null ? YearMonth.now(TransactionService.SERVICE_ZONE) : month;
        model.addAttribute("month", selected);
        model.addAttribute("days", calendar.findMonth(userId, selected));
        model.addAttribute("offset", selected.atDay(1).getDayOfWeek().getValue() - 1);
        return "calendar";
    }

    @GetMapping("/transactions")
    public String transactions(Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(defaultValue = "0") int page, Model model) {
        Long userId = memberId(authentication);
        YearMonth selected = month == null ? YearMonth.now(TransactionService.SERVICE_ZONE) : month;
        model.addAttribute("result", transactions.findTransactions(userId, selected, date,
                accountId, categoryId, type, page));
        model.addAttribute("month", selected);
        model.addAttribute("date", date);
        model.addAttribute("accountId", accountId);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("type", type);
        model.addAttribute("types", TransactionType.values());
        var categoryList = categoryService.findCategories(userId, null);
        model.addAttribute("categories", categoryList);
        model.addAttribute("categoryNames", categoryList.stream().collect(java.util.stream.Collectors.toMap(
                com.walletguardian.dto.CategoryView::getCategoryId, com.walletguardian.dto.CategoryView::getCategoryName)));
        var accountOptions = new java.util.ArrayList<>(accounts.findAccounts(userId));
        // 해제 계좌의 과거 거래 링크로 들어와도 선택된 본인 계좌를 유지한다.
        if (accountId != null && accountOptions.stream().noneMatch(account -> accountId.equals(account.getAccountId()))) {
            accountOptions.add(accounts.findAccount(userId, accountId));
        }
        model.addAttribute("accountOptions", accountOptions);
        return "category";
    }

    @GetMapping("/transactions/{id}")
    public String detail(Authentication authentication, @PathVariable Long id, Model model) {
        Long userId = memberId(authentication);
        model.addAttribute("selectedTransaction", transactions.findTransaction(userId, id));
        model.addAttribute("categoryOptions", transactions.categoryOptions(userId, id));
        return "category";
    }

    @PostMapping("/transactions/{id}/category")
    public String category(Authentication authentication, @PathVariable Long id,
            @RequestParam(required = false) Long categoryId, RedirectAttributes redirect) {
        transactions.changeCategory(memberId(authentication), id, categoryId);
        redirect.addFlashAttribute("message", "카테고리를 변경했습니다.");
        return "redirect:/member/transactions/" + id;
    }

    @PostMapping("/transactions/{id}/memo")
    public String memo(Authentication authentication, @PathVariable Long id,
            @RequestParam String memo, RedirectAttributes redirect) {
        transactions.changeMemo(memberId(authentication), id, memo);
        redirect.addFlashAttribute("message", "메모를 변경했습니다.");
        return "redirect:/member/transactions/" + id;
    }

    private Long memberId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails member)
                || member.getUser().getUserId() == null || member.getUser().getUserId() <= 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "인증된 회원 ID 연동이 필요합니다. 임시 회원으로 접근할 수 없습니다.");
        }
        return member.getUser().getUserId();
    }
}


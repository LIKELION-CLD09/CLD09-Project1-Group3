package com.walletguardian.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.YearMonth;
import com.walletguardian.service.*;
import com.walletguardian.security.CustomUserDetails;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.walletguardian.common.TransactionType;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final CalendarService calendar;
    private final CategoryService categories;
    private final TransactionService transactions;
    private final AccountService accounts;

    @GetMapping({"/home", "/calender", "/calendar"})
    public String home(Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month, Model model) {
        YearMonth selected = month == null ? YearMonth.now(TransactionService.SERVICE_ZONE) : month;
        model.addAttribute("month", selected);
        model.addAttribute("days", calendar.findMonth(memberId(authentication), selected));
        model.addAttribute("offset", selected.atDay(1).getDayOfWeek().getValue() - 1);
        return "calendar";
    }

    @GetMapping("/calculator")
    public String statistics(Authentication authentication) {
        memberId(authentication);
        return "calculator";
    }

    @GetMapping("/category")
    public String categories(Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page, Model model) {
        Long userId = memberId(authentication);
        YearMonth selected = month == null ? YearMonth.now(TransactionService.SERVICE_ZONE) : month;
        var categoryList = categories.findCategories(userId, null);
        model.addAttribute("categories", categoryList);
        model.addAttribute("categoryNames", categoryList.stream().collect(java.util.stream.Collectors.toMap(
                com.walletguardian.dto.CategoryView::getCategoryId, com.walletguardian.dto.CategoryView::getCategoryName)));
        model.addAttribute("accountOptions", accounts.findAccounts(userId));
        model.addAttribute("month", selected);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("types", TransactionType.values());
        var result = transactions.findTransactions(userId, selected, null, null, categoryId, null, page);
        model.addAttribute("result", result);
        model.addAttribute("transactions", result.getContent());
        return "category";
    }
    private Long memberId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails member)
                || member.getUser().getUserId() == null || member.getUser().getUserId() <= 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "인증된 회원 ID가 필요합니다.");
        }
        return member.getUser().getUserId();
    }
}

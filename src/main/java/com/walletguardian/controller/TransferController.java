package com.walletguardian.controller;

import com.walletguardian.domain.Account;
import com.walletguardian.dto.TransferForm;
import com.walletguardian.security.CustomUserDetails;
import com.walletguardian.service.AccountService;
import com.walletguardian.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class TransferController {

    private final AccountService accountService;
    private final TransferService transferService;

    @GetMapping({"/asset", "/transfer"})
    public String assetPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long userId = userDetails.getUser().getUserId();
        List<Account> accounts = accountService.getActiveAccounts(userId);

        BigDecimal totalAsset = accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("asset", totalAsset);
        model.addAttribute("accounts", accounts);
        return "asset";
    }

    @PostMapping({"/asset/transfer", "/transfer"})
    public String executeTransfer(@AuthenticationPrincipal CustomUserDetails userDetails,
                                  @ModelAttribute TransferForm form,
                                  RedirectAttributes redirectAttributes) {
        try {
            Long userId = userDetails.getUser().getUserId();
            transferService.executeTransfer(userId, form);
            redirectAttributes.addFlashAttribute("message", "송금이 성공적으로 완료되었습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/asset";
    }
}

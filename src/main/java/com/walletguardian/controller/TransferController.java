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

    @GetMapping("/asset")
    public String assetPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long userId = userDetails.getUser().getUserId();
        var accounts = accountService.findAccounts(userId);
        BigDecimal totalAsset = accountService.totalAssets(userId);

        model.addAttribute("asset", totalAsset.stripTrailingZeros().toPlainString());
        model.addAttribute("accounts", accounts);
        return "asset";
    }

    @GetMapping("/transfer")
    public String transferPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long userId = userDetails.getUser().getUserId();
        var accounts = accountService.findAccounts(userId);
        BigDecimal totalAsset = accountService.totalAssets(userId);

        model.addAttribute("asset", totalAsset.stripTrailingZeros().toPlainString());
        model.addAttribute("accounts", accounts);
        return "transfer";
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
        return "redirect:/transfer";
    }
}


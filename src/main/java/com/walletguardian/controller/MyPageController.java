package com.walletguardian.controller;

import com.walletguardian.dto.MyPageUpdateForm;
import com.walletguardian.security.CustomUserDetails;
import com.walletguardian.service.AccountService;
import com.walletguardian.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mypage")
@RequiredArgsConstructor
public class MyPageController {

    private final UserService userService;
    private final AccountService accountService;

    @GetMapping("/view")
    public String viewPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long userId = userDetails.getUser().getUserId();
        model.addAttribute("user", userService.getUser(userId));
        model.addAttribute("accounts", accountService.getActiveAccounts(userId));
        return "mypage-view";
    }

    @GetMapping("/edit")
    public String editPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long userId = userDetails.getUser().getUserId();
        model.addAttribute("user", userService.getUser(userId));
        model.addAttribute("accounts", accountService.getActiveAccounts(userId));
        return "mypage-edit";
    }

    @PostMapping("/edit")
    public String updateMyPage(@AuthenticationPrincipal CustomUserDetails userDetails,
                               @ModelAttribute MyPageUpdateForm form,
                               HttpServletRequest request,
                               HttpServletResponse response,
                               RedirectAttributes redirectAttributes) {
        try {
            Long userId = userDetails.getUser().getUserId();
            accountService.registerAccount(
                    userId,
                    form.getBankName(),
                    form.getAccountNumber(),
                    form.getAccountName(),
                    form.getBalance()
            );
            boolean passwordChanged = userService.updateProfile(userId, form.getNickname(), form.getNewPassword());

            if (passwordChanged) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null) {
                    new SecurityContextLogoutHandler().logout(request, response, auth);
                }
                return "redirect:/?pwChanged=true";
            }

            redirectAttributes.addFlashAttribute("message", "저장 완료되었습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mypage/edit";
    }

    @PostMapping("/accounts/{accountId}/delete")
    public String deleteAccount(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @PathVariable Long accountId,
                                RedirectAttributes redirectAttributes) {
        try {
            Long userId = userDetails.getUser().getUserId();
            accountService.deleteAccount(userId, accountId);
            redirectAttributes.addFlashAttribute("message", "계좌가 삭제되었습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mypage/edit";
    }
}

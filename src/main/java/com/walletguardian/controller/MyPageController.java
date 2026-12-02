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
@RequiredArgsConstructor
public class MyPageController {

    private final UserService userService;
    private final AccountService accountService;

    @GetMapping({"/my_info", "/mypage/view", "/mypage/edit"})
    public String myInfoPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model, HttpServletRequest request) {
        Long userId = userDetails.getUser().getUserId();
        model.addAttribute("user", userService.getUser(userId));
        model.addAttribute("accounts", accountService.findAccounts(userId));
        return request.getRequestURI().endsWith("/edit") ? "mypage-edit" : "mypage-view";
    }

    @PostMapping({"/my_info/edit", "/mypage/edit"})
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
        return "redirect:/my_info";
    }

    @PostMapping({"/my_info/accounts/{accountId}/delete", "/mypage/accounts/{accountId}/delete"})
    public String deleteAccount(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @PathVariable Long accountId,
                                RedirectAttributes redirectAttributes) {
        try {
            Long userId = userDetails.getUser().getUserId();
            accountService.disconnect(userId, accountId);
            redirectAttributes.addFlashAttribute("message", "계좌 연결이 해제되었습니다.");
        } catch (IllegalArgumentException | com.walletguardian.common.MemberOperationConflictException
                 | com.walletguardian.common.MemberDataNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mypage/edit";
    }
}

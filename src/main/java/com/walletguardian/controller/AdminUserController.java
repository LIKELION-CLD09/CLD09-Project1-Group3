package com.walletguardian.controller;

import com.walletguardian.dto.UserStatusRequest;
import com.walletguardian.dto.UserSummaryResponse;
import com.walletguardian.service.AdminAccessService;
import com.walletguardian.service.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping({"/admin/users", "/user_list"})
public class AdminUserController {
    private final AdminUserService adminUserService;
    private final AdminAccessService adminAccessService;

    // 회원 목록 조회 및 검색
    @GetMapping
    public String list(Authentication authentication,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model){
        adminAccessService.requireAdmin(authentication);

        model.addAttribute("users", adminUserService.findAll(status, keyword, page, size));
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);

        return "user_list";
    }

    // 회원 상세 조회
    @GetMapping("/{userId}")
    public String detail(Authentication authentication, @PathVariable Long userId, Model model){
        adminAccessService.requireAdmin(authentication);

        UserSummaryResponse user = adminUserService.findById(userId);

        UserStatusRequest userStatusRequest = new UserStatusRequest();
        userStatusRequest.setStatus(user.getStatus());

        model.addAttribute("user", user);
        model.addAttribute("userStatusRequest", userStatusRequest);

        return "admin/user/detail";
    }

    // 회원 상태 변경
    @PostMapping("/{userId}/status")
    public String updateStatus(Authentication authentication,
                               @PathVariable Long userId,
                               @Valid @ModelAttribute UserStatusRequest userStatusRequest,
                               BindingResult bindingResult,
                               Model model){
        adminAccessService.requireAdmin(authentication);

        if (bindingResult.hasErrors()){
            model.addAttribute("user", adminUserService.findById(userId));

            return "admin/user/detail";
        }

        adminUserService.updateStatus(userId, userStatusRequest.getStatus());

        return "redirect:/admin/users/" + userId;
    }
}
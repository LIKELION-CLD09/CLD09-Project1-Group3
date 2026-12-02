package com.walletguardian.controller;

import com.walletguardian.dto.NoticeRequest;
import com.walletguardian.dto.NoticeResponse;
import com.walletguardian.service.AdminAccessService;
import com.walletguardian.service.NoticeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AdminNoticeController {
    private final NoticeService noticeService;
    private final AdminAccessService adminAccessService;

    // 관리자 공지사항 목록 조회
    @GetMapping({"/admin/notices", "/notice"})
    public String list(Authentication authentication, Model model){
        adminAccessService.requireAdmin(authentication);
        model.addAttribute("notices", noticeService.findAll());

        return "notice";
    }

    // 공지사항 상세 조회
    @GetMapping("/admin/notices/{noticeId}")
    public String detail(Authentication authentication,
                         @PathVariable Long noticeId,
                         Model model){
        adminAccessService.requireAdmin(authentication);

        NoticeResponse notice = noticeService.findById(noticeId);
        model.addAttribute("notice", notice);

        return "notice_detail";
    }

    // 공지사항 등록 화면
    @GetMapping({"/admin/notices/new", "/notice_create"})
    public String createForm(Authentication authentication, Model model){
        adminAccessService.requireAdmin(authentication);
        model.addAttribute("noticeRequest", new NoticeRequest());

        return "notice_create";
    }

    // 공지사항 등록
    @PostMapping({"/admin/notices", "/notice"})
    public String create(Authentication authentication,
                         @Valid @ModelAttribute NoticeRequest noticeRequest,
                         BindingResult bindingResult){
        Long adminId = adminAccessService.requireAdmin(authentication);

        if (bindingResult.hasErrors()){
            return "notice_create";
        }

        noticeService.create(adminId, noticeRequest);

        return "redirect:/notice";
    }

    // 공지사항 수정 화면
    @GetMapping("/admin/notices/{noticeId}/edit")
    public String editForm(Authentication authentication,
                           @PathVariable Long noticeId,
                           Model model){
        adminAccessService.requireAdmin(authentication);

        NoticeResponse notice = noticeService.findById(noticeId);

        NoticeRequest noticeRequest = new NoticeRequest();
        noticeRequest.setTitle(notice.getTitle());
        noticeRequest.setContent(notice.getContent());

        model.addAttribute("noticeId", noticeId);
        model.addAttribute("noticeRequest", noticeRequest);

        return "notice_edit";
    }

    // 공지사항 수정
    @PostMapping("/admin/notices/{noticeId}/edit")
    public String update(Authentication authentication,
                         @PathVariable Long noticeId,
                         @Valid @ModelAttribute NoticeRequest noticeRequest,
                         BindingResult bindingResult,
                         Model model){
        adminAccessService.requireAdmin(authentication);

        if (bindingResult.hasErrors()){
            model.addAttribute("noticeId", noticeId);
            return "notice_edit";
        }

        noticeService.update(noticeId, noticeRequest);

        return "redirect:/admin/notices/" + noticeId;
    }

    // 공지사항 삭제
    @PostMapping("/admin/notices/{noticeId}/delete")
    public String delete(Authentication authentication,
                         @PathVariable Long noticeId){
        adminAccessService.requireAdmin(authentication);

        noticeService.delete(noticeId);

        return "redirect:/notice";
    }
}
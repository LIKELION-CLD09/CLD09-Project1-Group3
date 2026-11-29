package com.walletguardian.controller;

import com.walletguardian.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/notices")
public class NoticeController {
    private final NoticeService noticeService;

    // 공지사항 목록 조회
    @GetMapping
    public String list(Model model){
        model.addAttribute("notices", noticeService.findAll());

        return "notice/list";
    }

    // 공지사항 상세 조회
    @GetMapping("/{noticeId}")
    public String detail(@PathVariable Long noticeId, Model model){
        model.addAttribute("notice", noticeService.findById(noticeId));

        return "notice/detail";
    }
}

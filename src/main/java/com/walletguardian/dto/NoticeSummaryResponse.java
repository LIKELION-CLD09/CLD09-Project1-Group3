package com.walletguardian.dto;

import com.walletguardian.domain.Notice;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class NoticeSummaryResponse {
    private final Long noticeId;
    private final String title;
    private final LocalDateTime createdAt;
    private final String writer;
    private final String content;

    public NoticeSummaryResponse(Notice notice, String writer){
        this.noticeId = notice.getNoticeId();
        this.title = notice.getTitle();
        this.createdAt = notice.getCreatedAt();
        this.writer = writer;
        this.content = notice.getContent();
    }

    // 공지사항 번호 반환
    public Long getId(){
        return noticeId;
    }

    // 공지사항 작성 시간 반환
    public LocalDateTime getTime(){
        return createdAt;
    }
}
package com.walletguardian.dto;

import com.walletguardian.domain.Notice;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class NoticeSummaryResponse {
    private final Long noticeId;
    private final String title;
    private final LocalDateTime createdAt;

    public NoticeSummaryResponse(Notice notice){
        this.noticeId = notice.getNoticeId();
        this.title = notice.getTitle();
        this.createdAt = notice.getCreatedAt();
    }
}

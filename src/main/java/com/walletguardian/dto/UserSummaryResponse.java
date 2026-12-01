package com.walletguardian.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class UserSummaryResponse {
    private final Long userId;
    private final String loginId;
    private final String nickname;
    private final String role;
    private final String status;
    private final LocalDateTime createdAt;
}

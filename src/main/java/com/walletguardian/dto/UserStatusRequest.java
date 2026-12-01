package com.walletguardian.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserStatusRequest {
    @NotBlank(message = "회원 상태를 선택해주세요.")
    @Pattern(regexp = "ACTIVE|DORMANT|DELETED", message = "올바르지 않은 회원 상태입니다.")
    private String status;
}

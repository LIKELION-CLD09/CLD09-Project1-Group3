package com.walletguardian.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MyPageUpdateForm {
    private String nickname;
    private String newPassword;
    private String bankName;
    private String accountNumber;
    private String accountName;
    private BigDecimal balance;
}

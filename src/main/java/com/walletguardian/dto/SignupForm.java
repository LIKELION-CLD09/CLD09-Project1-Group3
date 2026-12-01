package com.walletguardian.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupForm {
    private String loginId;
    private String password;
    private String nickname;
}

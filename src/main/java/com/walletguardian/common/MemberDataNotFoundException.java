package com.walletguardian.common;

// 없는 데이터와 다른 회원의 데이터를 동일하게 처리
public class MemberDataNotFoundException extends RuntimeException {
    public MemberDataNotFoundException() {
        super("조회하거나 수정할 수 있는 데이터가 없습니다.");
    }
}


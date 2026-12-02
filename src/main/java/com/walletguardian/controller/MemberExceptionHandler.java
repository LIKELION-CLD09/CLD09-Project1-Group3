package com.walletguardian.controller;

import com.walletguardian.common.MemberDataNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice(assignableTypes = {MemberController.class, MemberManagementController.class, HomeController.class})
public class MemberExceptionHandler {
    @ExceptionHandler(com.walletguardian.common.MemberOperationConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String operationConflict(com.walletguardian.common.MemberOperationConflictException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "feature-error";
    }
    @ExceptionHandler(MemberDataNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(MemberDataNotFoundException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "feature-error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String invalid(IllegalArgumentException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "feature-error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflict(Model model) {
        model.addAttribute("message", "데이터가 변경되어 저장할 수 없습니다. 관련 항목을 다시 조회해 주세요.");
        return "feature-error";
    }
}


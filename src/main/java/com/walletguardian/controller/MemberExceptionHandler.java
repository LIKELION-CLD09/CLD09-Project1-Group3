package com.walletguardian.controller;

import com.walletguardian.common.MemberDataNotFoundException;
import com.walletguardian.common.MemberOperationConflictException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice(assignableTypes = {MemberController.class, MemberManagementController.class, HomeController.class})
public class MemberExceptionHandler {
    @ExceptionHandler({MemberOperationConflictException.class, MemberDataNotFoundException.class,
            IllegalArgumentException.class, DataIntegrityViolationException.class})
    public String alert(RuntimeException exception, HttpServletRequest request, RedirectAttributes redirect) {
        boolean databaseConflict = exception instanceof DataIntegrityViolationException;
        String message = databaseConflict
                ? "데이터가 변경되어 저장할 수 없습니다. 관련 항목을 다시 조회해 주세요."
                : exception.getMessage();
        redirect.addFlashAttribute("featureAlert", message);
        // DB 오류는 같은 조회를 반복하지 않도록 DB를 조회하지 않는 시작 화면으로 이동한다.
        if (databaseConflict) return "redirect:/";
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/member/transactions")) {
            if (!(exception instanceof MemberDataNotFoundException)
                    && "POST".equals(request.getMethod())
                    && path.matches("/member/transactions/[0-9]+/(memo|category)")) {
                return "redirect:" + path.substring(0, path.lastIndexOf('/'));
            }
            return "redirect:/category";
        }
        if (path.startsWith("/member/accounts")) {
            if (!(exception instanceof MemberDataNotFoundException)
                    && "POST".equals(request.getMethod())
                    && path.matches("/member/accounts/[0-9]+/(name|disconnect)")) {
                return "redirect:" + path.substring(0, path.lastIndexOf('/'));
            }
            return "redirect:/asset";
        }
        if (path.startsWith("/member/categories")) return "redirect:/member/categories";
        // 목록/달력 GET 자체가 실패한 경우 동일 요청으로 되돌려 무한 이동하지 않는다.
        return "redirect:/";
    }
}

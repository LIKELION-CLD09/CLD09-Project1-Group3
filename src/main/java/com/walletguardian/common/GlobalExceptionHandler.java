package com.walletguardian.common;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ModelAndView handleApiException(ApiException e){
        ModelAndView mav = new ModelAndView("member/error");
        mav.setStatus(e.getStatus());
        mav.addObject("status", e.getStatus().value());
        mav.addObject("message", e.getMessage());
        mav.addObject("errorCode", e.getErrorCode());

        return mav;
    }
}
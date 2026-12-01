package com.walletguardian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/home", "/calender"})
    public String home() {
        return "calender";
    }
}

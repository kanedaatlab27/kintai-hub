package com.example.kintai_hub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    // GET /login → ログインの画面（POST は Spring Security が受け取る）
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}

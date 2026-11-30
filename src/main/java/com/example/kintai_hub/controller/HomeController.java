package com.example.kintai_hub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // @ResponseBody を消すと、戻り値は「テンプレートの名前」になる
        return "index"; // templates/index.html を表示する
    }
}



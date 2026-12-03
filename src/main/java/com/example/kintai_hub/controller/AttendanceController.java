package com.example.kintai_hub.controller;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/attendance") // URL はすべて /attendance で始まる
public class AttendanceController {

    // 仮のデータ（09-04 でクラスに、09-06 でデータベースに変える）
    private final List<String> attendanceList = new ArrayList<>(List.of(
            "山田 太郎 / 2026-11-24 / 09:00-18:00",
            "田中 花子 / 2026-11-24 / 08:45-17:30",
            "鈴木 一郎 / 2026-11-24 / 10:00-19:00"));

    // GET /attendance → 一覧
    @GetMapping
    public String list(Model model) {
        model.addAttribute("attendances", attendanceList);
        return "attendance/list"; // templates/attendance/list.html を表示する
    }

    // GET /attendance/{id} → 詳細（id は 1 から始まる連番）
    @GetMapping("/{id}")
    public String detail(@PathVariable int id, Model model) {
        // 範囲外の id なら一覧に戻す
        if (id < 1 || id > attendanceList.size()) {
            return "redirect:/attendance";
        }
        model.addAttribute("id", id);
        model.addAttribute("attendance", attendanceList.get(id - 1));
        return "attendance/detail"; // templates/attendance/detail.html を表示する
    }

    // GET /attendance/new → 登録のフォームを表示する
    @GetMapping("/new")
    public String showForm() {
        return "attendance/form";
    }

    // POST /attendance/new → フォームの値を受け取り、登録する
    @PostMapping("/new")
    public String save(@RequestParam String employeeName,
            @RequestParam String workDate,
            @RequestParam String clockIn,
            @RequestParam String clockOut) {
        attendanceList.add(employeeName + " / " + workDate + " / "
                + clockIn + "-" + clockOut);
        return "redirect:/attendance"; // 登録したら、一覧へリダイレクトする
    }
}


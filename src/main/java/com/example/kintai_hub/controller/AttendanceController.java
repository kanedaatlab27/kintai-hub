package com.example.kintai_hub.controller;

import com.example.kintai_hub.entity.Attendance;
import com.example.kintai_hub.entity.AttendanceStatus;
import java.time.LocalDate;
import java.time.LocalTime;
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

    // 仮のデータ（09-06 で、データベースに変える）
    private final List<Attendance> attendanceList = new ArrayList<>(List.of(
            new Attendance(1L, "山田 太郎", LocalDate.of(2026, 11, 24),
                    LocalTime.of(9, 0), LocalTime.of(18, 0),
                    AttendanceStatus.APPROVED),
            new Attendance(2L, "田中 花子", LocalDate.of(2026, 11, 25),
                    LocalTime.of(8, 45), LocalTime.of(17, 30),
                    AttendanceStatus.PENDING),
            new Attendance(3L, "鈴木 一郎", LocalDate.of(2026, 11, 26),
                    LocalTime.of(10, 0), LocalTime.of(19, 0),
                    AttendanceStatus.REJECTED)));
    private long nextId = 4; // 次に登録する勤怠の id

    // GET /attendance → 一覧
    @GetMapping
    public String list(Model model) {
        long pendingCount = attendanceList.stream() // 申請中の数を数える
                .filter(a -> a.getStatus() == AttendanceStatus.PENDING)
                .count();
        model.addAttribute("attendances", attendanceList);
        model.addAttribute("pendingCount", pendingCount);
        return "attendance/list";
    }

    // GET /attendance/{id} → 詳細
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Attendance attendance = attendanceList.stream()
                .filter(a -> a.getId().equals(id)) // id が同じものだけ残す
                .findFirst()                       // 最初の 1 件
                .orElse(null);                     // なければ null
        if (attendance == null) {
            return "redirect:/attendance"; // ない id のときは、一覧へ戻す
        }
        model.addAttribute("attendance", attendance);
        return "attendance/detail";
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
        // フォームの値は文字列で届くので、LocalDate・LocalTime に変える
        Attendance attendance = new Attendance(nextId++, employeeName,
                LocalDate.parse(workDate), LocalTime.parse(clockIn),
                LocalTime.parse(clockOut), AttendanceStatus.PENDING);
        attendanceList.add(attendance);
        return "redirect:/attendance"; // 登録したら、一覧へリダイレクトする
    }
}


package com.example.kintai_hub.controller;

import com.example.kintai_hub.entity.Attendance;
import com.example.kintai_hub.entity.AttendanceStatus;
import com.example.kintai_hub.form.AttendanceForm;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.kintai_hub.exception.AttendanceNotFoundException;
import com.example.kintai_hub.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/attendance") // URL はすべて /attendance で始まる
@RequiredArgsConstructor // final のフィールドを受け取るコンストラクタを作る
public class AttendanceController {

    // データベースの操作（Spring Boot が、起動のときに渡す）
    private final AttendanceRepository attendanceRepository;


    // GET /attendance → 一覧
    @GetMapping
    public String list(Model model) {
        model.addAttribute("attendances",
                attendanceRepository.findAllByOrderByWorkDateDesc());
        model.addAttribute("pendingCount",
                attendanceRepository.countByStatus(AttendanceStatus.PENDING));
        return "attendance/list";
    }

    // GET /attendance/{id} → 詳細
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("attendance", findAttendance(id));
        return "attendance/detail";
    }


    // GET /attendance/new → 登録のフォームを表示する
    @GetMapping("/new")
    public String showForm(@ModelAttribute AttendanceForm attendanceForm) {
        return "attendance/form";
    }

    // GET /attendance/{id}/edit → 編集のフォーム（今の値を入れて表示する）
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Attendance attendance = findAttendance(id);
        // Entity から Form に詰め替える（入力欄に今の値が入る）
        AttendanceForm form = new AttendanceForm();
        form.setEmployeeName(attendance.getEmployeeName());
        form.setWorkDate(attendance.getWorkDate());
        form.setClockIn(attendance.getClockIn());
        form.setClockOut(attendance.getClockOut());
        model.addAttribute("attendanceForm", form);
        model.addAttribute("attendanceId", id);
        return "attendance/edit";
    }

    // POST /attendance/{id}/edit → 入力をチェックして、更新する
    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
            @Valid @ModelAttribute("attendanceForm") AttendanceForm form,
            BindingResult result, Model model, RedirectAttributes ra) {
        Attendance attendance = findAttendance(id); // ない id なら 404
        if (result.hasErrors()) {
            model.addAttribute("attendanceId", id); // 送り先の URL に使う
            return "attendance/edit";
        }
        attendance.setEmployeeName(form.getEmployeeName());
        attendance.setWorkDate(form.getWorkDate());
        attendance.setClockIn(form.getClockIn());
        attendance.setClockOut(form.getClockOut());
        attendance.setStatus(AttendanceStatus.PENDING); // 申請中に戻す
        attendanceRepository.save(attendance); // id があるので UPDATE される
        ra.addFlashAttribute("successMessage",
                "勤怠を更新しました（" + form.getEmployeeName() + "）");
        return "redirect:/attendance/" + id; // 更新したら、詳細へ
    }

    // POST /attendance/{id}/delete → 削除する
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Attendance attendance = findAttendance(id); // ない id なら 404
        attendanceRepository.delete(attendance); // DELETE される
        ra.addFlashAttribute("successMessage",
                "勤怠を削除しました（" + attendance.getEmployeeName() + "）");
        return "redirect:/attendance";
    }

    // POST /attendance/new → 入力をチェックして、登録する
    @PostMapping("/new")
    public String save(
            @Valid @ModelAttribute("attendanceForm") AttendanceForm form,
            BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "attendance/form"; // フォームをもう一度表示する
        }
        // Form から Entity に詰め替える（id はデータベースが決める）
        Attendance attendance = new Attendance();
        attendance.setEmployeeName(form.getEmployeeName());
        attendance.setWorkDate(form.getWorkDate());
        attendance.setClockIn(form.getClockIn());
        attendance.setClockOut(form.getClockOut());
        attendance.setStatus(AttendanceStatus.PENDING);
        attendanceRepository.save(attendance); // INSERT される
        ra.addFlashAttribute("successMessage",
                "勤怠を登録しました（" + form.getEmployeeName() + "）");
        return "redirect:/attendance"; // 登録したら、一覧へリダイレクトする
    }
     // id で勤怠を探す。見つからなければ例外を投げ、画面は 404 になる
     private Attendance findAttendance(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException(id));
    }


}


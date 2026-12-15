package com.example.kintai_hub.controller;

import com.example.kintai_hub.entity.Attendance;
import com.example.kintai_hub.entity.AttendanceStatus;
import com.example.kintai_hub.form.AttendanceForm;
import com.example.kintai_hub.service.AttendanceService;
import jakarta.validation.Valid;
import java.time.YearMonth;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/attendance") // URL はすべて /attendance で始まる
@RequiredArgsConstructor // final のフィールドを受け取るコンストラクタを作る
public class AttendanceController {

    // 勤怠の業務の処理（Repository ではなく、Service を受け取る）
    private final AttendanceService attendanceService;

    // GET /attendance → 一覧
    @GetMapping
    public String list(Model model) {
        model.addAttribute("attendances", attendanceService.findAll());
        model.addAttribute("pendingCount",
                attendanceService.countByStatus(AttendanceStatus.PENDING));
        model.addAttribute("approvedCount",
                attendanceService.countByStatus(AttendanceStatus.APPROVED));
        return "attendance/list";
    }

    // GET /attendance/{id} → 詳細（同じ月の勤怠の日数も出す）
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Attendance attendance = attendanceService.findById(id);
        model.addAttribute("attendance", attendance);
        model.addAttribute("monthDays", attendanceService.countDaysInMonth(
                attendance.getUser(),
                YearMonth.from(attendance.getWorkDate())));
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
        Attendance attendance = attendanceService.findById(id);
        // Entity から Form に詰め替える（入力欄に今の値が入る）
        AttendanceForm form = new AttendanceForm();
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
        if (result.hasErrors()) {
            model.addAttribute("attendanceId", id); // 送り先の URL に使う
            return "attendance/edit";
        }
        try {
            Attendance attendance = attendanceService.update(id, form);
            ra.addFlashAttribute("successMessage",
                    "勤怠を更新しました（"
                            + attendance.getUser().getDisplayName() + "）");
        } catch (IllegalStateException e) {
            result.rejectValue("workDate", "duplicate", e.getMessage());
            model.addAttribute("attendanceId", id);
            return "attendance/edit";
        }
        return "redirect:/attendance/" + id; // 更新したら、詳細へ
    }

    // POST /attendance/{id}/delete → 削除する
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Attendance attendance = attendanceService.delete(id); // 消した勤怠
        ra.addFlashAttribute("successMessage",
                "勤怠を削除しました（"
                        + attendance.getUser().getDisplayName() + "）");
        return "redirect:/attendance";
    }

    // POST /attendance/{id}/approve → 承認する
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Attendance attendance = attendanceService.approve(id);
            ra.addFlashAttribute("successMessage", "勤怠を承認しました（"
                    + attendance.getUser().getDisplayName() + "）");
        } catch (IllegalStateException e) {
            // 申請中でなかったとき：Service の例外の文を、そのまま画面に出す
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/attendance/" + id; // どちらも詳細へ戻る
    }

    // POST /attendance/new → チェックして、ログイン中のユーザーで登録する
    @PostMapping("/new")
    public String save(
            @Valid @ModelAttribute("attendanceForm") AttendanceForm form,
            BindingResult result,
            @AuthenticationPrincipal UserDetails loginUser,
            RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "attendance/form"; // フォームをもう一度表示する
        }
        try {
            Attendance attendance =
                    attendanceService.register(form, loginUser.getUsername());
            ra.addFlashAttribute("successMessage",
                    "勤怠を登録しました（"
                            + attendance.getUser().getDisplayName() + "）");
        } catch (IllegalStateException e) {
            // 業務の決まりに合わないとき：勤務日の欄に、例外の文を出す
            result.rejectValue("workDate", "duplicate", e.getMessage());
            return "attendance/form";
        }
        return "redirect:/attendance"; // 登録したら、一覧へリダイレクトする
    }
}

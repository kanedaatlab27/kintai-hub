package com.example.kintai_hub.service;

import com.example.kintai_hub.entity.Attendance;
import com.example.kintai_hub.entity.AttendanceStatus;
import com.example.kintai_hub.entity.User;
import com.example.kintai_hub.exception.AttendanceNotFoundException;
import com.example.kintai_hub.form.AttendanceForm;
import com.example.kintai_hub.repository.AttendanceRepository;
import com.example.kintai_hub.repository.UserRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 勤怠の業務の処理（Controller と Repository の間）
@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository; // ログイン中のユーザーを探す

    // 勤務日の新しい順で、全部取る
    @Transactional(readOnly = true)
    public List<Attendance> findAll() {
        return attendanceRepository.findAllByOrderByWorkDateDesc();
    }

    // 指定した状態の件数を数える
    @Transactional(readOnly = true)
    public long countByStatus(AttendanceStatus status) {
        return attendanceRepository.countByStatus(status);
    }

    // ユーザーの、指定した月の勤怠の日数（1 日に 1 件なので、件数が日数）
    @Transactional(readOnly = true)
    public long countDaysInMonth(User user, YearMonth month) {
        return attendanceRepository.countByUserAndWorkDateBetween(
                user, month.atDay(1), month.atEndOfMonth());
    }

    // id で勤怠を探す。見つからなければ例外を投げ、画面は 404 になる
    @Transactional(readOnly = true)
    public Attendance findById(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException(id));
    }

    // 勤怠を登録する（ログイン中のユーザーの勤怠として、申請中で始まる）
    @Transactional
    public Attendance register(AttendanceForm form, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "ユーザーが見つかりません：" + username));
        // 業務の決まり：同じユーザーの、同じ日の勤怠は 1 件だけ
        if (attendanceRepository.existsByUserAndWorkDate(
                user, form.getWorkDate())) {
            throw duplicateError(user, form.getWorkDate());
        }
        Attendance attendance = new Attendance();
        attendance.setUser(user); // だれの勤怠かは、ログインで決まる
        copyForm(form, attendance);
        attendance.setStatus(AttendanceStatus.PENDING);
        return attendanceRepository.save(attendance); // INSERT される
    }

    // 勤怠を更新する（直した勤怠は、申請中に戻して承認し直す）
    @Transactional
    public Attendance update(Long id, AttendanceForm form) {
        Attendance attendance = findById(id); // ない id なら 404
        // 自分の行を除いて、同じユーザー・同じ日の勤怠があるか
        if (attendanceRepository.existsByUserAndWorkDateAndIdNot(
                attendance.getUser(), form.getWorkDate(), id)) {
            throw duplicateError(attendance.getUser(), form.getWorkDate());
        }
        copyForm(form, attendance); // だれの勤怠か（user）は変えない
        attendance.setStatus(AttendanceStatus.PENDING);
        return attendanceRepository.save(attendance); // UPDATE される
    }

    // Form の値を Entity に詰め替える（user は変えない）
    private void copyForm(AttendanceForm form, Attendance attendance) {
        attendance.setWorkDate(form.getWorkDate());
        attendance.setClockIn(form.getClockIn());
        attendance.setClockOut(form.getClockOut());
    }

    // 同じユーザー・同じ日の重複エラー
    private IllegalStateException duplicateError(User user, LocalDate workDate) {
        return new IllegalStateException(user.getDisplayName() + "さんの "
                + workDate + " の勤怠は、もう登録されています");
    }

    // 承認する（申請中の勤怠だけ。ほかの状態なら例外を投げる）
    @Transactional
    public Attendance approve(Long id) {
        Attendance attendance = findById(id); // ない id なら 404
        if (!attendance.isPending()) {
            throw new IllegalStateException("申請中のデータのみ承認できます");
        }
        attendance.setStatus(AttendanceStatus.APPROVED);
        return attendanceRepository.save(attendance); // UPDATE される
    }

    // 勤怠を削除し、消した勤怠を返す
    @Transactional
    public Attendance delete(Long id) {
        Attendance attendance = findById(id);
        attendanceRepository.delete(attendance);
        return attendance;
    }
}

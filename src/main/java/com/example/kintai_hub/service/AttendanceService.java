package com.example.kintai_hub.service;

import com.example.kintai_hub.entity.Attendance;
import com.example.kintai_hub.entity.AttendanceStatus;
import com.example.kintai_hub.exception.AttendanceNotFoundException;
import com.example.kintai_hub.form.AttendanceForm;
import com.example.kintai_hub.repository.AttendanceRepository;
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

    // 社員の、指定した月の勤怠の日数（1 日に 1 件なので、件数が日数になる）
    @Transactional(readOnly = true)
    public long countDaysInMonth(String employeeName, YearMonth month) {
        return attendanceRepository.countByEmployeeNameAndWorkDateBetween(
                employeeName, month.atDay(1), month.atEndOfMonth());
    }

    // id で勤怠を探す。見つからなければ例外を投げ、画面は 404 になる
    @Transactional(readOnly = true)
    public Attendance findById(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException(id));
    }

    // 勤怠を登録する（登録した勤怠は、必ず申請中から始まる）
    @Transactional
    public Attendance register(AttendanceForm form) {
        // 業務の決まり：同じ社員の、同じ日の勤怠は 1 件だけ
        if (attendanceRepository.existsByEmployeeNameAndWorkDate(
                form.getEmployeeName(), form.getWorkDate())) {
            throw new IllegalStateException(form.getEmployeeName() + "さんの "
                    + form.getWorkDate() + " の勤怠は、もう登録されています");
        }
        Attendance attendance = new Attendance();
        copyForm(form, attendance);
        attendance.setStatus(AttendanceStatus.PENDING);
        return attendanceRepository.save(attendance); // INSERT される
    }

    // フォームの値で勤怠を更新する（状態は申請中に戻す）
    @Transactional
    public Attendance update(Long id, AttendanceForm form) {
        Attendance attendance = findById(id);
        copyForm(form, attendance);
        attendance.setStatus(AttendanceStatus.PENDING);
        return attendanceRepository.save(attendance);
    }

    // Form の値を Entity に詰め替える
    private void copyForm(AttendanceForm form, Attendance attendance) {
        attendance.setEmployeeName(form.getEmployeeName());
        attendance.setWorkDate(form.getWorkDate());
        attendance.setClockIn(form.getClockIn());
        attendance.setClockOut(form.getClockOut());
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

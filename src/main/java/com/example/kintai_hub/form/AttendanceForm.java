package com.example.kintai_hub.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;

// 勤怠登録のフォームの値を受け取るクラス（チェックのルールも書く）
public class AttendanceForm {

    @NotBlank(message = "社員名を入力してください")
    @Size(max = 50, message = "社員名は 50 文字以内で入力してください")
    private String employeeName;

    @NotNull(message = "勤務日を入力してください")
    @DateTimeFormat(pattern = "yyyy-MM-dd") // input type="date" が送る形
    private LocalDate workDate;

    @NotNull(message = "出勤時刻を入力してください")
    @DateTimeFormat(pattern = "HH:mm") // input type="time" が送る形
    private LocalTime clockIn;

    @NotNull(message = "退勤時刻を入力してください")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime clockOut;

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public LocalTime getClockIn() {
        return clockIn;
    }

    public void setClockIn(LocalTime clockIn) {
        this.clockIn = clockIn;
    }

    public LocalTime getClockOut() {
        return clockOut;
    }

    public void setClockOut(LocalTime clockOut) {
        this.clockOut = clockOut;
    }

    // 退勤が出勤より後か（プロパティ名は timeOrderValid）
    @AssertTrue(message = "退勤時刻は出勤時刻より後にしてください")
    public boolean isTimeOrderValid() {
        if (clockIn == null || clockOut == null) {
            return true; // 未入力は @NotNull に任せる
        }
        return clockOut.isAfter(clockIn);
    }
}

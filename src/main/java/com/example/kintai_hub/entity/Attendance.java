package com.example.kintai_hub.entity;

import java.time.LocalDate;
import java.time.LocalTime;

// 勤怠 1 件分のデータ（09-06 で、データベースのテーブルの 1 行に対応させる）
public class Attendance {

    private Long id;                  // 勤怠の番号
    private String employeeName;      // 社員名
    private LocalDate workDate;       // 勤務日
    private LocalTime clockIn;        // 出勤時刻
    private LocalTime clockOut;       // 退勤時刻
    private AttendanceStatus status;  // 状態

    public Attendance(Long id, String employeeName, LocalDate workDate,
            LocalTime clockIn, LocalTime clockOut, AttendanceStatus status) {
        this.id = id;
        this.employeeName = employeeName;
        this.workDate = workDate;
        this.clockIn = clockIn;
        this.clockOut = clockOut;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeName() {
        return employeeName;
    }
    public LocalDate getWorkDate() {
        return workDate;
    }

    public LocalTime getClockIn() {
        return clockIn;
    }

    public LocalTime getClockOut() {
        return clockOut;
    }

    public AttendanceStatus getStatus() {
        return status;
    }
}


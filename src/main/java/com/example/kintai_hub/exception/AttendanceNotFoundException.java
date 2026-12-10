package com.example.kintai_hub.exception;

// 指定した id の勤怠が見つからないときの例外（404 にする）
public class AttendanceNotFoundException extends RuntimeException {

    public AttendanceNotFoundException(Long id) {
        super("勤怠が見つかりません: id=" + id);
    }
}

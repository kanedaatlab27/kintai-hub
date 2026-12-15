package com.example.kintai_hub.config;

import com.example.kintai_hub.entity.Attendance;
import com.example.kintai_hub.entity.AttendanceStatus;
import com.example.kintai_hub.entity.Role;
import com.example.kintai_hub.entity.User;
import com.example.kintai_hub.repository.AttendanceRepository;
import com.example.kintai_hub.repository.UserRepository;
import com.example.kintai_hub.service.UserService;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

// 開発（dev）のときだけ、見本のユーザーと勤怠を入れる
@Component
@Profile("dev")
@RequiredArgsConstructor
public class InitialDataLoader implements ApplicationRunner {

    private final UserService userService;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;

    // アプリの起動が終わったときに、1 回だけ呼ばれる
    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return; // ユーザーが 1 人でもいるときは、何もしない
        }
        // 見本のユーザー（パスワードは、練習用の値）
        userService.create("admin", "admin123", "管理者", Role.ADMIN);
        User yamada = userService.create(
                "yamada", "yamada123", "山田 太郎", Role.USER);
        User tanaka = userService.create(
                "tanaka", "tanaka123", "田中 花子", Role.USER);
        User suzuki = userService.create(
                "suzuki", "suzuki123", "鈴木 一郎", Role.USER);

        // 見本の勤怠（09-06 と同じ 3 件）
        addAttendance(yamada, "2026-11-24", "09:00", "18:00",
                AttendanceStatus.APPROVED);
        addAttendance(tanaka, "2026-11-25", "08:45", "17:30",
                AttendanceStatus.PENDING);
        addAttendance(suzuki, "2026-11-26", "10:00", "19:00",
                AttendanceStatus.REJECTED);
    }

    // 見本の勤怠を 1 件入れる
    private void addAttendance(User user, String date, String clockIn,
            String clockOut, AttendanceStatus status) {
        Attendance attendance = new Attendance();
        attendance.setUser(user);
        attendance.setWorkDate(LocalDate.parse(date));
        attendance.setClockIn(LocalTime.parse(clockIn));
        attendance.setClockOut(LocalTime.parse(clockOut));
        attendance.setStatus(status);
        attendanceRepository.save(attendance);
    }
}

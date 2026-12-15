package com.example.kintai_hub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 勤怠 1 件分のデータ（attendances のテーブルの 1 行に対応する）
@Entity
@Table(name = "attendances")
@Getter
@Setter
@NoArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 番号は DB が決める
    private Long id;

    @ManyToOne                       // 多くの勤怠が、1 人のユーザーを指す
    @JoinColumn(name = "user_id", nullable = false) // 外部キーの列
    private User user;               // だれの勤怠か

    @Column(nullable = false)
    private LocalDate workDate;      // 勤務日

    @Column(nullable = false)
    private LocalTime clockIn;       // 出勤時刻

    @Column(nullable = false)
    private LocalTime clockOut;      // 退勤時刻

    @Enumerated(EnumType.STRING)     // PENDING などの名前で保存する
    @Column(nullable = false, length = 20)
    private AttendanceStatus status; // 状態

    // 勤務時間（出勤から退勤まで）を「9:00」の形で返す（09-04 の実践 2）
    public String getWorkingTime() {
        long minutes = ChronoUnit.MINUTES.between(clockIn, clockOut);
        return String.format("%d:%02d", minutes / 60, minutes % 60);
    }

    // 申請中かどうか（承認できるかの判断と、ボタンの表示に使う）
    public boolean isPending() {
        return status == AttendanceStatus.PENDING;
    }
}

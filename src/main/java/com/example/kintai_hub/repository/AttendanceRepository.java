package com.example.kintai_hub.repository;

import com.example.kintai_hub.entity.Attendance;
import com.example.kintai_hub.entity.AttendanceStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// 勤怠のデータベース操作（メソッド名から SQL が作られる）
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // 勤務日の新しい順で、全部取る
    List<Attendance> findAllByOrderByWorkDateDesc();

    // 指定した状態の件数を数える
    long countByStatus(AttendanceStatus status);
}

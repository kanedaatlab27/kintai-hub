package com.example.kintai_hub.repository;

import com.example.kintai_hub.entity.Attendance;
import com.example.kintai_hub.entity.AttendanceStatus;
import com.example.kintai_hub.entity.User;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// 勤怠のデータベース操作（メソッド名から SQL が作られる）
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // 勤務日の新しい順で、全部取る
    List<Attendance> findAllByOrderByWorkDateDesc();

    // 指定した状態の件数を数える
    long countByStatus(AttendanceStatus status);

    // 同じユーザー・同じ勤務日の勤怠があるか（あれば true）
    boolean existsByUserAndWorkDate(User user, LocalDate workDate);

    // 同じユーザー・同じ勤務日の、ほかの行（id がちがう行）があるか
    boolean existsByUserAndWorkDateAndIdNot(User user, LocalDate workDate,
            Long id);

    // ユーザーと、勤務日の範囲（start から end まで）で件数を数える
    long countByUserAndWorkDateBetween(User user, LocalDate start,
            LocalDate end);
}

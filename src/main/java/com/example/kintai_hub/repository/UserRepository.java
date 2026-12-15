package com.example.kintai_hub.repository;

import com.example.kintai_hub.entity.Role;
import com.example.kintai_hub.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// users のテーブルを操作する
public interface UserRepository extends JpaRepository<User, Long> {

    // ログイン ID でユーザーを探す（ログインのときに使う）
    Optional<User> findByUsername(String username);

    // 指定した役割のユーザーがいるか（本番の管理者を作るときに使う）
    boolean existsByRole(Role role);
}

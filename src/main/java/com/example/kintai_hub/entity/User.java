package com.example.kintai_hub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users") // ログインするユーザー（user は予約語なので複数形）
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;     // ログイン ID（ほかの人と重ならない）

    @Column(nullable = false, length = 100)
    private String password;     // パスワードのハッシュ（元の文字ではない）

    @Column(nullable = false, length = 50)
    private String displayName;  // 画面に出す名前（山田 太郎 など）

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;           // 役割（USER か ADMIN）

    @Column(nullable = false)
    private boolean enabled;     // false ならログインできない（09-09）
}

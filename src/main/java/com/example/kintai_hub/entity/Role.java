package com.example.kintai_hub.entity;

// ユーザーの役割（一般ユーザーと管理者）
public enum Role {
    USER("一般"),
    ADMIN("管理者");

    private final String label; // 画面に出す名前（09-09 で使う）

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

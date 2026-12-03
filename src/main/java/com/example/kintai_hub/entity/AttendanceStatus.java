package com.example.kintai_hub.entity;

// 勤怠の状態（06-07 の 7.2 の enum に、バッジの色を足したもの）
public enum AttendanceStatus {
    PENDING("申請中", "bg-warning text-dark"),
    APPROVED("承認済", "bg-success"),
    REJECTED("差戻し", "bg-danger");

    private final String label;       // 画面に出す名前
    private final String badgeClass;  // バッジの色（Bootstrap の class）

    AttendanceStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}


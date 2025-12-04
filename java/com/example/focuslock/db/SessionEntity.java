package com.example.focuslock.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sessions")
public class SessionEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String dayKey;           // yyyy-MM-dd
    public long startAt;            // wall millis
    public long endAt;              // wall millis
    public long plannedFocusMillis; // 用户设定
    public long actualFocusMillis;  // 实际（不含 pause）
    public long allowanceMillis;    // 白名单使用总时长
    public String endReason;        // "COMPLETE" / "MANUAL"

    public SessionEntity(String dayKey, long startAt, long endAt,
                         long plannedFocusMillis, long actualFocusMillis,
                         long allowanceMillis, String endReason) {
        this.dayKey = dayKey;
        this.startAt = startAt;
        this.endAt = endAt;
        this.plannedFocusMillis = plannedFocusMillis;
        this.actualFocusMillis = actualFocusMillis;
        this.allowanceMillis = allowanceMillis;
        this.endReason = endReason;
    }
}

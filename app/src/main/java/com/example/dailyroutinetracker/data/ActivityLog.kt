package com.example.dailyroutinetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 活動記錄實體 */
@Entity(tableName = "activity_logs")
data class ActivityLog(
        @PrimaryKey(autoGenerate = true) val id: Long = 0,
        val activityName: String, // 使用者輸入的活動名稱 (如：讀微積分)
        val category: String, // 所選分類名稱
        val startTime: Long, // 開始時間 (毫秒)
        val endTime: Long, // 結束時間 (毫秒)
        val durationMinutes: Long // 持續時間 (分鐘)
)

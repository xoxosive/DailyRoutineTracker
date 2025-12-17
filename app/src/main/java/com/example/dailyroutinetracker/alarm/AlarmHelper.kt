package com.example.dailyroutinetracker.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import java.util.Calendar

/** 鬧鐘輔助類別 - 封裝 AlarmManager 操作 提供設定、取消鬧鐘的統一介面，處理 Android 版本相容性 */
class AlarmHelper(private val context: Context) {

    companion object {
        private const val TAG = "AlarmHelper"
        private const val ALARM_REQUEST_CODE = 1000
    }

    /**
     * 設定鬧鐘
     * @param hour 小時 (0-23)
     * @param minute 分鐘 (0-59)
     * @return 鬧鐘時間戳，失敗返回 -1
     */
    fun setAlarm(hour: Int, minute: Int): Long {
        try {
            // 檢查權限
            if (!checkAlarmPermission()) {
                Log.w(TAG, "沒有設定精確鬧鐘的權限")
                return -1
            }

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            // 計算鬧鐘時間
            val calendar =
                    Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)

                        // 如果設定的時間已經過了，就設定為明天
                        if (timeInMillis <= System.currentTimeMillis()) {
                            add(Calendar.DAY_OF_MONTH, 1)
                        }
                    }

            // 建立 PendingIntent
            val intent = Intent(context, WakeUpAlarmReceiver::class.java)
            val pendingIntent =
                    PendingIntent.getBroadcast(
                            context,
                            ALARM_REQUEST_CODE,
                            intent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

            // 使用 setAlarmClock 方法（最準確，會在狀態列顯示鬧鐘圖示）
            val alarmClockInfo = AlarmManager.AlarmClockInfo(calendar.timeInMillis, pendingIntent)
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)

            Log.d(
                    TAG,
                    "鬧鐘已設定：${String.format("%02d:%02d", hour, minute)}，時間戳：${calendar.timeInMillis}"
            )
            return calendar.timeInMillis
        } catch (e: Exception) {
            Log.e(TAG, "設定鬧鐘失敗", e)
            return -1
        }
    }

    /** 取消鬧鐘 */
    fun cancelAlarm() {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, WakeUpAlarmReceiver::class.java)
            val pendingIntent =
                    PendingIntent.getBroadcast(
                            context,
                            ALARM_REQUEST_CODE,
                            intent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
            alarmManager.cancel(pendingIntent)
            Log.d(TAG, "鬧鐘已取消")
        } catch (e: Exception) {
            Log.e(TAG, "取消鬧鐘失敗", e)
        }
    }

    /** 檢查是否有設定精確鬧鐘的權限 (Android 12+) */
    fun checkAlarmPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true // Android 12 以下不需要此權限
        }
    }

    /** 開啟設定頁面以授予精確鬧鐘權限 (Android 12+) */
    fun openAlarmPermissionSettings(): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
        } else {
            null
        }
    }
}

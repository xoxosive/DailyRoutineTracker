package com.example.dailyroutinetracker.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import com.example.dailyroutinetracker.data.ActivityLog
import com.example.dailyroutinetracker.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** 起床鬧鐘廣播接收器 當鬧鐘時間到達時觸發，負責記錄睡眠時間並啟動鬧鐘響鈴介面 */
class WakeUpAlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "WakeUpAlarmReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "鬧鐘被觸發")

        val pendingResult = goAsync()

        try {
            // 記錄睡眠時間
            recordSleepTime(context)

            // 直接啟動全螢幕鬧鐘介面（使用 WakeLock 確保螢幕喚醒）
            launchWakeUpActivity(context)

            Log.d(TAG, "鬧鐘處理完成")
        } catch (e: Exception) {
            Log.e(TAG, "處理鬧鐘時發生錯誤", e)
        } finally {
            pendingResult.finish()
        }
    }

    /** 記錄睡眠時間到資料庫 */
    private fun recordSleepTime(context: Context) {
        val prefs = context.getSharedPreferences("sleep_prefs", Context.MODE_PRIVATE)
        val sleepState = prefs.getString("sleep_state", null)
        val sleepStartTime = prefs.getLong("sleep_start_time", 0L)

        // 只有在睡眠中狀態才記錄
        if (sleepState == "SLEEPING" && sleepStartTime > 0) {
            val endTime = System.currentTimeMillis()
            val durationMinutes = (endTime - sleepStartTime) / 60000

            // 儲存到資料庫
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val database = AppDatabase.getDatabase(context)
                    val log =
                            ActivityLog(
                                    activityName = "睡眠",
                                    category = "睡眠",
                                    startTime = sleepStartTime,
                                    endTime = endTime,
                                    durationMinutes =
                                            if (durationMinutes < 1) 1 else durationMinutes
                            )
                    database.activityLogDao().insert(log)
                    Log.d(TAG, "睡眠時間已記錄：$durationMinutes 分鐘")
                } catch (e: Exception) {
                    Log.e(TAG, "記錄睡眠時間失敗", e)
                }
            }

            // 清除睡眠狀態
            prefs.edit()
                    .remove("sleep_state")
                    .remove("alarm_time")
                    .remove("sleep_start_time")
                    .remove("alarm_hour")
                    .remove("alarm_minute")
                    .apply()
        }
    }

    /** 直接啟動全螢幕鬧鐘介面，使用 WakeLock 確保即使螢幕關閉也能喚醒 */
    private fun launchWakeUpActivity(context: Context) {
        // 先取得 WakeLock 以確保 CPU 保持運行並喚醒螢幕
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager

        @Suppress("DEPRECATION")
        val wakeLock =
                powerManager.newWakeLock(
                        PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                                PowerManager.ACQUIRE_CAUSES_WAKEUP or
                                PowerManager.ON_AFTER_RELEASE,
                        "DailyRoutineTracker::AlarmReceiverWakeLock"
                )

        // 取得 WakeLock，最多持有 5 秒（足夠 Activity 啟動）
        wakeLock.acquire(5000L)

        try {
            val wakeUpIntent =
                    Intent(context, WakeUpActivity::class.java).apply {
                        flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    }

            context.startActivity(wakeUpIntent)
            Log.d(TAG, "已直接啟動 WakeUpActivity（使用 WakeLock 喚醒螢幕）")
        } finally {
            // WakeLock 會在 5 秒後自動釋放，或由 Activity 的 WakeLock 接管
        }
    }
}

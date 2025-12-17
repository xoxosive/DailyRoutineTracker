package com.example.dailyroutinetracker.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.dailyroutinetracker.data.ActivityLog
import com.example.dailyroutinetracker.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** 起床鬧鐘廣播接收器 當鬧鐘時間到達時觸發，負責記錄睡眠時間並啟動鬧鐘響鈴介面 */
class WakeUpAlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "WakeUpAlarmReceiver"
        const val CHANNEL_ID = "WAKE_UP_ALARM_CHANNEL"
        const val NOTIFICATION_ID = 2001
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "鬧鐘被觸發")

        val pendingResult = goAsync()

        try {
            // 記錄睡眠時間
            recordSleepTime(context)

            // 創建通知渠道
            createNotificationChannel(context)

            // 啟動全螢幕鬧鐘介面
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

    /** 啟動全螢幕鬧鐘關閉介面 */
    private fun launchWakeUpActivity(context: Context) {
        // 直接啟動全螢幕鬧鐘介面
        val fullScreenIntent =
                Intent(context, WakeUpActivity::class.java).apply {
                    flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                }

        // 立即啟動 Activity
        context.startActivity(fullScreenIntent)
        Log.d(TAG, "已啟動 WakeUpActivity")

        // 同時顯示簡單通知作為備用
        showSimpleNotification(context)
    }

    /** 顯示簡單通知作為備用 */
    private fun showSimpleNotification(context: Context) {
        val notification =
                NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                        .setContentTitle("起床鬧鐘")
                        .setContentText("點擊返回鬧鐘")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_ALARM)
                        .setAutoCancel(true)
                        .build()

        val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    /** 建立通知渠道 */
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                    NotificationChannel(CHANNEL_ID, "起床鬧鐘", NotificationManager.IMPORTANCE_HIGH)
                            .apply {
                                description = "用於顯示起床鬧鐘通知"
                                val audioAttributes =
                                        AudioAttributes.Builder()
                                                .setUsage(AudioAttributes.USAGE_ALARM)
                                                .setContentType(
                                                        AudioAttributes.CONTENT_TYPE_SONIFICATION
                                                )
                                                .build()
                                setSound(
                                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                                        audioAttributes
                                )
                                enableVibration(true)
                                vibrationPattern = longArrayOf(0, 1000, 500, 1000)
                            }

            val notificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}

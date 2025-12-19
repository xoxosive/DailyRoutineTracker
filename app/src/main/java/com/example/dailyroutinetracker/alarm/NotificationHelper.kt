package com.example.dailyroutinetracker.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/** 通知輔助類 負責初始化和管理鬧鐘通知渠道 */
object NotificationHelper {

        const val ALARM_CHANNEL_ID = "WAKE_UP_ALARM_CHANNEL"
        const val ALARM_NOTIFICATION_ID = 2001

        /**
         * 初始化鬧鐘通知渠道 必須在 Android 8.0 (API 26) 以上版本創建通知渠道後才能發送通知
         *
         * @param context Application Context
         */
        fun createAlarmNotificationChannel(context: Context) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val channel =
                                NotificationChannel(
                                                ALARM_CHANNEL_ID,
                                                "起床鬧鐘",
                                                NotificationManager
                                                        .IMPORTANCE_HIGH // HIGH 重要度確保通知彈出
                                        )
                                        .apply {
                                                description = "用於顯示起床鬧鐘通知"

                                                // 不設定通知音效，避免與 WakeUpViewModel 的鈴聲重複播放
                                                setSound(null, null)

                                                // 啟用震動
                                                enableVibration(true)
                                                vibrationPattern = longArrayOf(0, 1000, 500, 1000)

                                                // 允許繞過勿擾模式
                                                setBypassDnd(true)

                                                // 設定鎖定畫面可見性
                                                lockscreenVisibility =
                                                        android.app.Notification.VISIBILITY_PUBLIC
                                        }

                        val notificationManager =
                                context.getSystemService(Context.NOTIFICATION_SERVICE) as
                                        NotificationManager
                        notificationManager.createNotificationChannel(channel)
                }
        }

        /** 取消鬧鐘通知 */
        fun cancelAlarmNotification(context: Context) {
                val notificationManager =
                        context.getSystemService(Context.NOTIFICATION_SERVICE) as
                                NotificationManager
                notificationManager.cancel(ALARM_NOTIFICATION_ID)
        }
}

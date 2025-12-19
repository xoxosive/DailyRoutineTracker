package com.example.dailyroutinetracker.alarm

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.dailyroutinetracker.databinding.ActivityWakeUpBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 鬧鐘響鈴全螢幕介面 當鬧鐘時間到達時顯示，讓使用者可以關閉鬧鐘 */
class WakeUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWakeUpBinding
    private val viewModel: WakeUpViewModel by viewModels()
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityWakeUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 設定為可以在鎖定畫面上顯示
        setupLockScreenDisplay()

        // 顯示當前時間
        updateTimeDisplay()

        // 設定關閉按鈕
        binding.dismissButton.setOnClickListener { viewModel.dismissAlarm() }

        // 觀察關閉狀態
        viewModel.isDismissed.observe(this) { isDismissed ->
            if (isDismissed) {
                finish()
            }
        }

        // 隱藏 ActionBar
        supportActionBar?.hide()
    }

    /** 設定鎖定畫面顯示 */
    private fun setupLockScreenDisplay() {
        // 取得 WakeLock 來強制喚醒螢幕（即使在深度睡眠中）
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or 
            PowerManager.ACQUIRE_CAUSES_WAKEUP or
            PowerManager.ON_AFTER_RELEASE,
            "DailyRoutineTracker::WakeUpAlarm"
        )
        wakeLock?.acquire(10 * 60 * 1000L) // 10分鐘超時，防止意外一直持有
        
        // 設定 Window 屬性以在鎖屏上顯示
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            // Android 8.1 (API 27) 及以上
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            
            // 保持螢幕開啟
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            // Android 8.0 及以下使用舊的 flags
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        // 請求解除鍵盤鎖（Android 8.0+）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        }
    }

    /** 更新時間顯示 */
    private fun updateTimeDisplay() {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFormat = SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.getDefault())
        val now = Date()

        binding.currentTimeText.text = timeFormat.format(now)
        binding.currentDateText.text = dateFormat.format(now)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // 防止使用者按返回鍵關閉，必須點擊關閉按鈕
        // 不執行任何操作
    }

    override fun onDestroy() {
        // 釋放 WakeLock 避免電池消耗
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
            }
        }
        super.onDestroy()
        // ViewModel 會自動清理資源
    }
}

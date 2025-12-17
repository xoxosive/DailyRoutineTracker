package com.example.dailyroutinetracker.alarm

import android.app.Application
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/** 鬧鐘響鈴介面的 ViewModel 管理鈴聲、震動和關閉邏輯 */
class WakeUpViewModel(application: Application) : AndroidViewModel(application) {

    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null

    private val _isDismissed = MutableLiveData<Boolean>(false)
    val isDismissed: LiveData<Boolean> = _isDismissed

    init {
        startAlarmSound()
        startVibration()
    }

    /** 播放鬧鐘鈴聲 */
    private fun startAlarmSound() {
        try {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ringtone = RingtoneManager.getRingtone(getApplication(), alarmUri)
            ringtone?.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /** 開始震動 */
    private fun startVibration() {
        vibrator =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager =
                            getApplication<Application>()
                                    .getSystemService(
                                            android.content.Context.VIBRATOR_MANAGER_SERVICE
                                    ) as
                                    VibratorManager
                    vibratorManager.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getApplication<Application>()
                            .getSystemService(android.content.Context.VIBRATOR_SERVICE) as
                            Vibrator
                }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 200, 500), 0))
        } else {
            @Suppress("DEPRECATION") vibrator?.vibrate(longArrayOf(0, 500, 200, 500), 0)
        }
    }

    /** 關閉鬧鐘（停止鈴聲和震動） */
    fun dismissAlarm() {
        stopAlarmSound()
        stopVibration()
        _isDismissed.value = true
    }

    /** 停止鬧鐘鈴聲 */
    private fun stopAlarmSound() {
        try {
            ringtone?.stop()
            ringtone = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /** 停止震動 */
    private fun stopVibration() {
        try {
            vibrator?.cancel()
            vibrator = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCleared() {
        super.onCleared()
        // 確保資源被釋放
        stopAlarmSound()
        stopVibration()
    }
}

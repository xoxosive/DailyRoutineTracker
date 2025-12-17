package com.example.dailyroutinetracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.dailyroutinetracker.data.AppRepository
import java.util.Calendar

/** 睡眠狀態列舉 */
enum class SleepState {
    IDLE, // 未設定
    ALARM_SET, // 已設定鬧鐘，等待開始睡覺
    SLEEPING // 正在睡眠中
}

/** 睡眠頁面 ViewModel */
class SleepViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository = (application as DailyRoutineApp).repository
    private val prefs = application.getSharedPreferences("sleep_prefs", 0)

    // ===== 睡眠狀態 =====
    private val _sleepState = MutableLiveData<SleepState>()
    val sleepState: LiveData<SleepState> = _sleepState

    // ===== 鬧鐘時間 =====
    private val _alarmHour = MutableLiveData<Int>()
    val alarmHour: LiveData<Int> = _alarmHour

    private val _alarmMinute = MutableLiveData<Int>()
    val alarmMinute: LiveData<Int> = _alarmMinute

    // ===== 鬧鐘時間戳 =====
    private val _alarmTimeMillis = MutableLiveData<Long>()
    val alarmTimeMillis: LiveData<Long> = _alarmTimeMillis

    // ===== 訊息事件 =====
    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> = _toastMessage

    init {
        // 從 SharedPreferences 恢復狀態
        restoreState()
    }

    private fun restoreState() {
        val savedState = prefs.getString("sleep_state", SleepState.IDLE.name)
        val savedAlarmTime = prefs.getLong("alarm_time", 0L)
        val savedSleepStart = prefs.getLong("sleep_start_time", 0L)

        when (savedState) {
            SleepState.SLEEPING.name -> {
                if (savedAlarmTime > System.currentTimeMillis()) {
                    _sleepState.value = SleepState.SLEEPING
                    _alarmTimeMillis.value = savedAlarmTime
                    val cal = Calendar.getInstance().apply { timeInMillis = savedAlarmTime }
                    _alarmHour.value = cal.get(Calendar.HOUR_OF_DAY)
                    _alarmMinute.value = cal.get(Calendar.MINUTE)
                } else {
                    // 鬧鐘時間已過，重置狀態
                    clearState()
                }
            }
            SleepState.ALARM_SET.name -> {
                if (savedAlarmTime > System.currentTimeMillis()) {
                    _sleepState.value = SleepState.ALARM_SET
                    _alarmTimeMillis.value = savedAlarmTime
                    val cal = Calendar.getInstance().apply { timeInMillis = savedAlarmTime }
                    _alarmHour.value = cal.get(Calendar.HOUR_OF_DAY)
                    _alarmMinute.value = cal.get(Calendar.MINUTE)
                } else {
                    clearState()
                }
            }
            else -> {
                _sleepState.value = SleepState.IDLE
            }
        }
    }

    /** 設定鬧鐘時間 */
    fun setAlarmTime(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val alarmCal =
                Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)

                    // 如果設定的時間已過，設為明天
                    if (before(now)) {
                        add(Calendar.DAY_OF_MONTH, 1)
                    }
                }

        val alarmTime = alarmCal.timeInMillis
        _alarmHour.value = hour
        _alarmMinute.value = minute
        _alarmTimeMillis.value = alarmTime
        _sleepState.value = SleepState.ALARM_SET

        // 儲存到 SharedPreferences
        prefs.edit()
                .putString("sleep_state", SleepState.ALARM_SET.name)
                .putLong("alarm_time", alarmTime)
                .putInt("alarm_hour", hour)
                .putInt("alarm_minute", minute)
                .apply()

        _toastMessage.value = "鬧鐘已設定"
        return alarmTime
    }

    /** 開始睡覺 - 記錄睡眠開始時間 */
    fun startSleep() {
        val sleepStartTime = System.currentTimeMillis()

        prefs.edit()
                .putString("sleep_state", SleepState.SLEEPING.name)
                .putLong("sleep_start_time", sleepStartTime)
                .apply()

        _sleepState.value = SleepState.SLEEPING
        _toastMessage.value = "晚安！祝你好眠 💤"
    }

    /** 取消睡眠 */
    fun cancelSleep() {
        clearState()
        _toastMessage.value = "已取消睡眠"
    }

    /** 重新載入狀態（從 SharedPreferences） */
    fun reloadState() {
        restoreState()
    }

    /** 清除狀態 */
    private fun clearState() {
        prefs.edit()
                .remove("sleep_state")
                .remove("alarm_time")
                .remove("sleep_start_time")
                .remove("alarm_hour")
                .remove("alarm_minute")
                .apply()

        _sleepState.value = SleepState.IDLE
        _alarmTimeMillis.value = 0L
    }

    /** 取得格式化的鬧鐘時間文字 */
    fun getFormattedAlarmTime(): String {
        val hour = _alarmHour.value ?: 7
        val minute = _alarmMinute.value ?: 0
        val amPm = if (hour < 12) "AM" else "PM"
        val displayHour = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
        return String.format("%02d:%02d %s", displayHour, minute, amPm)
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    companion object {
        const val PREFS_NAME = "sleep_prefs"
        const val KEY_SLEEP_STATE = "sleep_state"
        const val KEY_ALARM_TIME = "alarm_time"
        const val KEY_SLEEP_START_TIME = "sleep_start_time"
    }
}

package com.example.dailyroutinetracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.dailyroutinetracker.data.ActivityLog
import com.example.dailyroutinetracker.data.AppRepository
import com.example.dailyroutinetracker.data.Category
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 首頁 ViewModel - 管理計時器、分類、活動記錄邏輯 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository = (application as DailyRoutineApp).repository

    // ===== 分類資料 =====
    val allCategories: LiveData<List<Category>> = repository.allCategories

    private val _selectedCategory = MutableLiveData<String>("讀書")
    val selectedCategory: LiveData<String> = _selectedCategory

    // ===== 計時器狀態 =====
    private val _isTimerRunning = MutableLiveData<Boolean>(false)
    val isTimerRunning: LiveData<Boolean> = _isTimerRunning

    private val _timerSeconds = MutableLiveData<Long>(0L)
    val timerSeconds: LiveData<Long> = _timerSeconds

    private val _timerText = MutableLiveData<String>("00:00:00")
    val timerText: LiveData<String> = _timerText

    private var timerJob: Job? = null
    private var timerStartTime: Long = 0L

    // ===== 訊息事件 =====
    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> = _toastMessage

    // ===== 分類操作 =====

    fun selectCategory(categoryName: String) {
        _selectedCategory.value = categoryName
    }

    fun addCategory(name: String) {
        if (name.isBlank()) {
            _toastMessage.value = "分類名稱不能為空"
            return
        }

        viewModelScope.launch {
            if (repository.isCategoryExists(name)) {
                _toastMessage.postValue("此分類已存在")
            } else {
                repository.insertCategory(Category(name = name))
                _toastMessage.postValue("已新增分類：$name")
            }
        }
    }

    // ===== 計時器操作 =====

    fun startTimer() {
        if (_isTimerRunning.value == true) return

        timerStartTime = System.currentTimeMillis()
        _isTimerRunning.value = true

        timerJob =
                viewModelScope.launch {
                    while (true) {
                        val elapsed = (System.currentTimeMillis() - timerStartTime) / 1000
                        _timerSeconds.postValue(elapsed)
                        _timerText.postValue(formatTime(elapsed))
                        delay(1000)
                    }
                }
    }

    fun stopTimer(activityName: String): Boolean {
        if (_isTimerRunning.value != true) return false

        timerJob?.cancel()
        _isTimerRunning.value = false

        val endTime = System.currentTimeMillis()
        val durationMinutes = (endTime - timerStartTime) / 60000

        if (activityName.isBlank()) {
            _toastMessage.value = "請輸入活動名稱"
            // 重置計時器
            _timerSeconds.value = 0L
            _timerText.value = "00:00:00"
            return false
        }

        // 儲存活動記錄
        viewModelScope.launch {
            val log =
                    ActivityLog(
                            activityName = activityName,
                            category = _selectedCategory.value ?: "其他",
                            startTime = timerStartTime,
                            endTime = endTime,
                            durationMinutes = if (durationMinutes < 1) 1 else durationMinutes
                    )
            repository.insertLog(log)
            _toastMessage.postValue("已記錄：$activityName")
        }

        // 重置計時器
        _timerSeconds.value = 0L
        _timerText.value = "00:00:00"
        return true
    }

    // ===== 工具方法 =====

    private fun formatTime(totalSeconds: Long): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

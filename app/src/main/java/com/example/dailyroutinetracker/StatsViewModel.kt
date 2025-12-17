package com.example.dailyroutinetracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import com.example.dailyroutinetracker.data.AppRepository
import com.example.dailyroutinetracker.data.CategoryStats
import java.util.Calendar

/** 統計分析 ViewModel */
class StatsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository = (application as DailyRoutineApp).repository

    // 計算本週開始時間（週一凌晨）
    private val startOfWeek: Long
        get() {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            // 如果今天是週日，回到上週一
            if (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                calendar.add(Calendar.WEEK_OF_YEAR, -1)
            }

            return calendar.timeInMillis
        }

    val categoryStats: LiveData<List<CategoryStats>> = repository.getCategoryStats()
    val categoryStatsThisWeek: LiveData<List<CategoryStats>> =
            repository.getCategoryStatsThisWeek(startOfWeek)
    val totalMinutesThisWeek: LiveData<Long?> = repository.getTotalMinutesThisWeek(startOfWeek)

    // 計算平均每日時數
    val averageMinutesPerDay: MediatorLiveData<Double> =
            MediatorLiveData<Double>().apply {
                addSource(totalMinutesThisWeek) { total -> value = (total ?: 0L).toDouble() / 7.0 }
            }
}

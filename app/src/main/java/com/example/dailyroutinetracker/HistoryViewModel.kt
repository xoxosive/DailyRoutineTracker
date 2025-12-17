package com.example.dailyroutinetracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.dailyroutinetracker.data.ActivityLog
import com.example.dailyroutinetracker.data.AppRepository
import kotlinx.coroutines.launch

/** 歷史紀錄 ViewModel */
class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository = (application as DailyRoutineApp).repository

    val allLogs: LiveData<List<ActivityLog>> = repository.allLogs

    fun deleteLog(log: ActivityLog) {
        viewModelScope.launch { repository.deleteLog(log) }
    }

    fun deleteLogById(id: Long) {
        viewModelScope.launch { repository.deleteLogById(id) }
    }
}

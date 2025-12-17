package com.example.dailyroutinetracker

import android.app.Application
import com.example.dailyroutinetracker.data.AppDatabase
import com.example.dailyroutinetracker.data.AppRepository

/** Application 類別 - 初始化資料庫和 Repository */
class DailyRoutineApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val repository: AppRepository by lazy { AppRepository(database) }
}

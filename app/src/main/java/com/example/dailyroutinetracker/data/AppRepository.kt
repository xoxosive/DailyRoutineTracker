package com.example.dailyroutinetracker.data

import androidx.lifecycle.LiveData

/** 資料倉庫 - 統一管理資料存取 */
class AppRepository(private val database: AppDatabase) {

    private val categoryDao = database.categoryDao()
    private val activityLogDao = database.activityLogDao()

    // ===== 分類操作 =====

    val allCategories: LiveData<List<Category>> = categoryDao.getAllCategories()

    suspend fun insertCategory(category: Category) {
        categoryDao.insert(category)
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.delete(category)
    }

    suspend fun isCategoryExists(name: String): Boolean {
        return categoryDao.getCategoryCountByName(name) > 0
    }

    // ===== 活動記錄操作 =====

    val allLogs: LiveData<List<ActivityLog>> = activityLogDao.getAllLogs()

    suspend fun insertLog(log: ActivityLog): Long {
        return activityLogDao.insert(log)
    }

    suspend fun deleteLog(log: ActivityLog) {
        activityLogDao.delete(log)
    }

    suspend fun deleteLogById(id: Long) {
        activityLogDao.deleteById(id)
    }

    // ===== 統計資料 =====

    fun getCategoryStats(): LiveData<List<CategoryStats>> {
        return activityLogDao.getCategoryStats()
    }

    fun getCategoryStatsThisWeek(startOfWeek: Long): LiveData<List<CategoryStats>> {
        return activityLogDao.getCategoryStatsThisWeek(startOfWeek)
    }

    fun getTotalMinutesThisWeek(startOfWeek: Long): LiveData<Long?> {
        return activityLogDao.getTotalMinutesThisWeek(startOfWeek)
    }
}

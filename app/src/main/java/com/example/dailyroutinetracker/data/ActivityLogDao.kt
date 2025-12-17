package com.example.dailyroutinetracker.data

import androidx.lifecycle.LiveData
import androidx.room.*

/** 活動記錄 DAO */
@Dao
interface ActivityLogDao {

    @Query("SELECT * FROM activity_logs ORDER BY startTime DESC")
    fun getAllLogs(): LiveData<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs ORDER BY startTime DESC")
    suspend fun getAllLogsSync(): List<ActivityLog>

    @Query("SELECT * FROM activity_logs WHERE startTime >= :startOfWeek ORDER BY startTime DESC")
    fun getLogsThisWeek(startOfWeek: Long): LiveData<List<ActivityLog>>

    @Query(
            "SELECT category, SUM(durationMinutes) as totalMinutes FROM activity_logs GROUP BY category"
    )
    fun getCategoryStats(): LiveData<List<CategoryStats>>

    @Query(
            "SELECT category, SUM(durationMinutes) as totalMinutes FROM activity_logs WHERE startTime >= :startOfWeek GROUP BY category"
    )
    fun getCategoryStatsThisWeek(startOfWeek: Long): LiveData<List<CategoryStats>>

    @Insert suspend fun insert(log: ActivityLog): Long

    @Delete suspend fun delete(log: ActivityLog)

    @Query("DELETE FROM activity_logs WHERE id = :id") suspend fun deleteById(id: Long)

    @Query("SELECT SUM(durationMinutes) FROM activity_logs WHERE startTime >= :startOfWeek")
    fun getTotalMinutesThisWeek(startOfWeek: Long): LiveData<Long?>
}

/** 分類統計資料類別 */
data class CategoryStats(val category: String, val totalMinutes: Long)

package com.example.dailyroutinetracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.dailyroutinetracker.data.ActivityLog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** 歷史紀錄列表適配器 */
class HistoryAdapter(private val onDeleteClick: (ActivityLog) -> Unit) :
        ListAdapter<ActivityLog, HistoryAdapter.HistoryViewHolder>(DiffCallback) {

    // 分類顏色對應
    private val categoryColors =
            mapOf(
                    "讀書" to R.color.category_blue,
                    "運動" to R.color.category_orange,
                    "睡眠" to R.color.category_purple,
                    "娛樂" to R.color.category_pink
            )

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val colorBar: View = itemView.findViewById(R.id.colorBar)
        val activityName: TextView = itemView.findViewById(R.id.activityName)
        val categoryTag: TextView = itemView.findViewById(R.id.categoryTag)
        val timeRange: TextView = itemView.findViewById(R.id.timeRange)
        val duration: TextView = itemView.findViewById(R.id.duration)
        val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val log = getItem(position)

        // 設定分類顏色條
        val colorRes = categoryColors[log.category] ?: R.color.category_teal
        holder.colorBar.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, colorRes)
        )

        // 設定活動名稱
        holder.activityName.text = log.activityName

        // 設定分類標籤
        holder.categoryTag.text = log.category

        // 設定時間範圍
        holder.timeRange.text = formatTimeRange(log.startTime, log.endTime)

        // 設定持續時間
        holder.duration.text = formatDuration(log.durationMinutes)

        // 刪除按鈕點擊
        holder.deleteButton.setOnClickListener { onDeleteClick(log) }
    }

    private fun formatTimeRange(startTime: Long, endTime: Long): String {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val startStr = timeFormat.format(Date(startTime))
        val endStr = timeFormat.format(Date(endTime))

        // 判斷是今天還是其他日期
        val dayPrefix = getDayPrefix(startTime)
        return "$dayPrefix $startStr - $endStr"
    }

    private fun getDayPrefix(timestamp: Long): String {
        val calendar = Calendar.getInstance()
        val today = calendar.get(Calendar.DAY_OF_YEAR)
        val currentYear = calendar.get(Calendar.YEAR)

        calendar.timeInMillis = timestamp
        val targetDay = calendar.get(Calendar.DAY_OF_YEAR)
        val targetYear = calendar.get(Calendar.YEAR)

        return when {
            currentYear == targetYear && today == targetDay -> "今天,"
            currentYear == targetYear && today - targetDay == 1 -> "昨天,"
            else -> {
                val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
                dateFormat.format(Date(timestamp)) + ","
            }
        }
    }

    private fun formatDuration(minutes: Long): String {
        return when {
            minutes >= 60 -> {
                val hours = minutes / 60.0
                String.format("%.1f hr", hours)
            }
            else -> "$minutes min"
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<ActivityLog>() {
        override fun areItemsTheSame(oldItem: ActivityLog, newItem: ActivityLog): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ActivityLog, newItem: ActivityLog): Boolean {
            return oldItem == newItem
        }
    }
}

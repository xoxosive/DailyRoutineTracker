package com.example.dailyroutinetracker

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.dailyroutinetracker.databinding.FragmentStatsBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter

class StatsFragment : Fragment() {

    private var _binding: FragmentStatsBinding? = null
    private val binding
        get() = _binding!!

    private val viewModel: StatsViewModel by viewModels()

    // 分類顏色對應
    private val categoryColors =
            mapOf(
                    "讀書" to R.color.category_blue,
                    "運動" to R.color.category_orange,
                    "睡覺" to R.color.category_purple,
                    "娛樂" to R.color.category_pink
            )

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBarChart()
        setupObservers()
    }

    private fun setupBarChart() {
        binding.barChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            setFitBars(true)

            // X 軸設定
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textSize = 12f
                textColor = ContextCompat.getColor(requireContext(), R.color.text_primary)
            }

            // 左 Y 軸設定
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#E0E0E0")
                axisMinimum = 0f
                textSize = 11f
                textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
            }

            // 隱藏右 Y 軸
            axisRight.isEnabled = false

            // 動畫
            animateY(1000)
        }
    }

    private fun setupObservers() {
        viewModel.categoryStats.observe(viewLifecycleOwner) { stats ->
            if (stats.isEmpty()) {
                binding.barChart.visibility = View.GONE
                binding.emptyStateText.visibility = View.VISIBLE
            } else {
                binding.barChart.visibility = View.VISIBLE
                binding.emptyStateText.visibility = View.GONE
                updateBarChart(stats.map { it.category to it.totalMinutes })
            }
        }

        viewModel.totalMinutesThisWeek.observe(viewLifecycleOwner) { totalMinutes ->
            val hours = (totalMinutes ?: 0L) / 60.0
            binding.weeklyTotalText.text = String.format("本週總時數：%.1f 小時", hours)
        }

        viewModel.averageMinutesPerDay.observe(viewLifecycleOwner) { avgMinutes ->
            val hours = avgMinutes / 60.0
            binding.dailyAverageText.text = String.format("平均每日：%.1f 小時", hours)
        }
    }

    private fun updateBarChart(data: List<Pair<String, Long>>) {
        val entries = mutableListOf<BarEntry>()
        val labels = mutableListOf<String>()
        val colors = mutableListOf<Int>()

        data.forEachIndexed { index, (category, minutes) ->
            val hours = minutes / 60f
            entries.add(BarEntry(index.toFloat(), hours))
            labels.add(category)

            val colorRes = categoryColors[category] ?: R.color.category_teal
            colors.add(ContextCompat.getColor(requireContext(), colorRes))
        }

        val dataSet =
                BarDataSet(entries, "").apply {
                    setColors(colors)
                    valueTextSize = 12f
                    valueTextColor = ContextCompat.getColor(requireContext(), R.color.text_primary)

                    // 格式化數值為 1 位小數
                    valueFormatter =
                            object : ValueFormatter() {
                                override fun getFormattedValue(value: Float): String {
                                    return String.format("%.1f", value)
                                }
                            }
                }

        binding.barChart.apply {
            this.data = BarData(dataSet).apply { barWidth = 0.6f }
            xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            xAxis.labelCount = labels.size
            invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(): StatsFragment {
            return StatsFragment()
        }
    }
}

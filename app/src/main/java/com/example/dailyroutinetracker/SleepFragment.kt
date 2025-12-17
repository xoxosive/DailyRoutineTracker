package com.example.dailyroutinetracker

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.dailyroutinetracker.databinding.FragmentSleepBinding

class SleepFragment : Fragment() {

    private var _binding: FragmentSleepBinding? = null
    private val binding
        get() = _binding!!

    private val viewModel: SleepViewModel by viewModels()

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSleepBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        // 每次畫面恢復時重新檢查狀態，確保在關閉鬧鐘後能正確更新UI
        viewModel.reloadState()
    }

    private fun setupObservers() {
        // 觀察睡眠狀態
        viewModel.sleepState.observe(viewLifecycleOwner) { state -> updateUI(state) }

        // 觀察 Toast 訊息
        viewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearToastMessage()
            }
        }
    }

    private fun updateUI(state: SleepState) {
        when (state) {
            SleepState.IDLE -> {
                // 顯示 TimePicker 和設定按鈕
                binding.timePicker.visibility = View.VISIBLE
                binding.setAlarmButton.visibility = View.VISIBLE
                binding.sleepingContainer.visibility = View.GONE
                binding.inSleepContainer.visibility = View.GONE
                binding.titleText.text = "設定起床鬧鐘"
            }
            SleepState.ALARM_SET -> {
                // 顯示已設定狀態和開始睡覺按鈕
                binding.timePicker.visibility = View.GONE
                binding.setAlarmButton.visibility = View.GONE
                binding.sleepingContainer.visibility = View.VISIBLE
                binding.inSleepContainer.visibility = View.GONE
                binding.titleText.text = "準備睡覺"
                binding.alarmTimeText.text = viewModel.getFormattedAlarmTime()
                binding.sleepStatusText.text = "鬧鐘已設定，按下按鈕開始睡覺"
            }
            SleepState.SLEEPING -> {
                // 顯示睡眠中狀態
                binding.timePicker.visibility = View.GONE
                binding.setAlarmButton.visibility = View.GONE
                binding.sleepingContainer.visibility = View.GONE
                binding.inSleepContainer.visibility = View.VISIBLE
                binding.titleText.text = "睡眠中"
                binding.wakeUpTimeText.text = "預計起床：${viewModel.getFormattedAlarmTime()}"
            }
        }
    }

    private fun setupClickListeners() {
        // 設定鬧鐘按鈕
        binding.setAlarmButton.setOnClickListener { handleSetAlarm() }

        // 開始睡覺按鈕
        binding.startSleepButton.setOnClickListener { viewModel.startSleep() }

        // 取消睡眠按鈕
        binding.cancelSleepButton.setOnClickListener { showCancelConfirmDialog() }
    }

    private fun handleSetAlarm() {
        // 取得 TimePicker 時間
        val hour = binding.timePicker.hour
        val minute = binding.timePicker.minute

        // 使用新的 AlarmHelper 設定鬧鐘
        val alarmHelper = com.example.dailyroutinetracker.alarm.AlarmHelper(requireContext())

        // 檢查權限
        if (!alarmHelper.checkAlarmPermission()) {
            Toast.makeText(requireContext(), "請在設定中允許此應用程式設定精確鬧鐘", Toast.LENGTH_LONG).show()
            // 引導使用者到設定頁面
            val intent = alarmHelper.openAlarmPermissionSettings()
            intent?.let { startActivity(it) }
            return
        }

        // 設定鬧鐘
        val alarmTime = alarmHelper.setAlarm(hour, minute)
        if (alarmTime > 0) {
            // 更新 ViewModel 狀態
            viewModel.setAlarmTime(hour, minute)
            val formattedTime = String.format("%02d:%02d", hour, minute)
            Toast.makeText(requireContext(), "鬧鐘已設定：$formattedTime", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "設定鬧鐘失敗", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showCancelConfirmDialog() {
        AlertDialog.Builder(requireContext())
                .setTitle("取消睡眠")
                .setMessage("確定要取消睡眠嗎？鬧鐘也會一併取消。")
                .setPositiveButton("確定") { _, _ ->
                    // 使用新的 AlarmHelper 取消鬧鐘
                    val alarmHelper =
                            com.example.dailyroutinetracker.alarm.AlarmHelper(requireContext())
                    alarmHelper.cancelAlarm()
                    viewModel.cancelSleep()
                }
                .setNegativeButton("取消", null)
                .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(): SleepFragment {
            return SleepFragment()
        }
    }
}

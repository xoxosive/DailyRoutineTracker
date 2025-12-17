package com.example.dailyroutinetracker

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.dailyroutinetracker.databinding.FragmentHomeBinding
import com.google.android.material.chip.Chip

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding
        get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        // 觀察分類資料
        viewModel.allCategories.observe(viewLifecycleOwner) { categories ->
            // 過濾掉「睡覺」分類，因為睡眠功能已獨立
            val filteredCategories = categories.filter { it.name != "睡覺" }
            updateChipGroup(filteredCategories.map { it.name })
        }

        // 觀察計時器文字
        viewModel.timerText.observe(viewLifecycleOwner) { text -> binding.timerText.text = text }

        // 觀察計時器運行狀態
        viewModel.isTimerRunning.observe(viewLifecycleOwner) { isRunning ->
            updateButtonState(isRunning)
        }

        // 觀察 Toast 訊息
        viewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearToastMessage()
            }
        }
    }

    private fun updateChipGroup(categoryNames: List<String>) {
        binding.chipGroup.removeAllViews()

        // 新增分類 Chips
        categoryNames.forEachIndexed { index, name ->
            val chip = createCategoryChip(name, index == 0)
            binding.chipGroup.addView(chip)
        }

        // 新增 "+" Chip
        val addChip = createAddChip()
        binding.chipGroup.addView(addChip)
    }

    private fun createCategoryChip(name: String, isSelected: Boolean): Chip {
        return Chip(requireContext()).apply {
            text = name
            isCheckable = true
            isChecked = isSelected

            // 選中時的樣式
            setChipBackgroundColorResource(
                    if (isSelected) R.color.primary_green else R.color.unselected_chip_gray
            )
            setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            if (isSelected) R.color.white else R.color.text_primary
                    )
            )

            setOnCheckedChangeListener { _, checked ->
                if (checked) {
                    viewModel.selectCategory(name)
                    // 更新所有 Chips 的樣式
                    updateChipStyles()
                }
            }
        }
    }

    private fun createAddChip(): Chip {
        return Chip(requireContext()).apply {
            text = "+"
            isCheckable = false
            setChipBackgroundColorResource(android.R.color.transparent)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
            textSize = 18f

            setOnClickListener { showAddCategoryDialog() }
        }
    }

    private fun updateChipStyles() {
        val selectedCategory = viewModel.selectedCategory.value
        for (i in 0 until binding.chipGroup.childCount) {
            val chip = binding.chipGroup.getChildAt(i) as? Chip ?: continue
            if (chip.text == "+") continue

            val isSelected = chip.text == selectedCategory
            chip.setChipBackgroundColorResource(
                    if (isSelected) R.color.primary_green else R.color.unselected_chip_gray
            )
            chip.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            if (isSelected) R.color.white else R.color.text_primary
                    )
            )
        }
    }

    private fun showAddCategoryDialog() {
        val editText =
                EditText(requireContext()).apply {
                    hint = "輸入新分類名稱"
                    setPadding(48, 32, 48, 32)
                }

        AlertDialog.Builder(requireContext())
                .setTitle("新增分類")
                .setView(editText)
                .setPositiveButton("確定") { _, _ ->
                    val name = editText.text.toString().trim()
                    viewModel.addCategory(name)
                }
                .setNegativeButton("取消", null)
                .show()
    }

    private fun updateButtonState(isRunning: Boolean) {
        binding.actionButton.text = if (isRunning) "結束" else "開始"
        binding.actionButton.setIconResource(
                if (isRunning) android.R.drawable.ic_media_pause else R.drawable.ic_play
        )
    }

    private fun setupClickListeners() {
        binding.actionButton.setOnClickListener { handleTimerMode() }
    }

    private fun handleTimerMode() {
        if (viewModel.isTimerRunning.value == true) {
            // 結束計時
            val activityName = binding.activityNameInput.text?.toString()?.trim() ?: ""
            if (viewModel.stopTimer(activityName)) {
                binding.activityNameInput.text?.clear()
            }
        } else {
            // 開始計時
            viewModel.startTimer()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(): HomeFragment {
            return HomeFragment()
        }
    }
}

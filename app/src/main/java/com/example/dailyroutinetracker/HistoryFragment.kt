package com.example.dailyroutinetracker

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dailyroutinetracker.data.ActivityLog
import com.example.dailyroutinetracker.databinding.FragmentHistoryBinding

class HistoryFragment : Fragment() {

        private var _binding: FragmentHistoryBinding? = null
        private val binding
                get() = _binding!!

        private val viewModel: HistoryViewModel by viewModels()
        private lateinit var adapter: HistoryAdapter

        override fun onCreateView(
                inflater: LayoutInflater,
                container: ViewGroup?,
                savedInstanceState: Bundle?
        ): View {
                _binding = FragmentHistoryBinding.inflate(inflater, container, false)
                return binding.root
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
                super.onViewCreated(view, savedInstanceState)

                setupRecyclerView()
                setupObservers()
        }

        private fun setupRecyclerView() {
                adapter = HistoryAdapter { log -> showDeleteConfirmDialog(log) }

                binding.historyRecyclerView.layoutManager = LinearLayoutManager(requireContext())
                binding.historyRecyclerView.adapter = adapter
        }

        private fun setupObservers() {
                viewModel.allLogs.observe(viewLifecycleOwner) { logs ->
                        adapter.submitList(logs)

                        // 顯示/隱藏空狀態
                        if (logs.isEmpty()) {
                                binding.emptyStateText.visibility = View.VISIBLE
                                binding.historyRecyclerView.visibility = View.GONE
                        } else {
                                binding.emptyStateText.visibility = View.GONE
                                binding.historyRecyclerView.visibility = View.VISIBLE
                        }
                }
        }

        private fun showDeleteConfirmDialog(log: ActivityLog) {
                AlertDialog.Builder(requireContext())
                        .setTitle("刪除記錄")
                        .setMessage("確定要刪除「${log.activityName}」嗎？")
                        .setPositiveButton("刪除") { _, _ ->
                                viewModel.deleteLog(log)
                                Toast.makeText(requireContext(), "已刪除", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("取消", null)
                        .show()
        }

        override fun onDestroyView() {
                super.onDestroyView()
                _binding = null
        }

        companion object {
                fun newInstance(): HistoryFragment {
                        return HistoryFragment()
                }
        }
}

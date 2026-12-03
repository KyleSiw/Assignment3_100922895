package com.example.assignment_3_kyle_siwazalian.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.assignment_3_kyle_siwazalian.R
import com.example.assignment_3_kyle_siwazalian.TacoBellApplication
import com.example.assignment_3_kyle_siwazalian.databinding.FragmentHistoryBinding
import com.example.assignment_3_kyle_siwazalian.util.DateUtils
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch

/**
 * Screen for querying saved Taco Bell order plans for a specific date and browsing
 * all saved order plans ordered by date descending.
 */
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistoryViewModel by viewModels {
        val app = requireActivity().application as TacoBellApplication
        HistoryViewModel.Factory(app.repository)
    }

    private val orderPlanAdapter = OrderPlanAdapter()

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

        binding.rvOrderPlans.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = orderPlanAdapter
        }

        binding.btnQueryDate.setOnClickListener {
            showQueryDatePicker()
        }

        binding.btnClearFilter.setOnClickListener {
            viewModel.clearDateFilter()
        }

        observeHistoryState()
    }

    /**
     * Opens a MaterialDatePicker so the user can query saved order plans for a chosen date.
     */
    private fun showQueryDatePicker() {
        val activeKey = viewModel.uiState.value.filterDateKey
        val initialSelection = activeKey?.let { DateUtils.dateKeyToUtcMillis(it) }
            ?: MaterialDatePicker.todayInUtcMilliseconds()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.history_date_picker_title)
            .setSelection(initialSelection)
            .build()

        picker.addOnPositiveButtonClickListener { utcMillis ->
            viewModel.filterByDateFromPicker(utcMillis)
        }
        picker.show(parentFragmentManager, HISTORY_DATE_PICKER_TAG)
    }

    private fun observeHistoryState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    orderPlanAdapter.submitList(state.plans)

                    binding.btnClearFilter.isVisible = state.isFiltered
                    binding.tvPlanCountBadge.text = resources.getQuantityString(
                        R.plurals.history_plan_count,
                        state.plans.size,
                        state.plans.size
                    )

                    val activeDateKey = state.filterDateKey
                    if (activeDateKey != null) {
                        val displayDate = DateUtils.formatDisplayDate(activeDateKey)
                        binding.tvHistorySubtitle.text =
                            getString(R.string.history_subtitle_filtered, displayDate)
                        binding.tvHistoryEmptyState.text =
                            getString(R.string.history_empty_for_date, displayDate)
                    } else {
                        binding.tvHistorySubtitle.text = getString(R.string.history_subtitle_all)
                        binding.tvHistoryEmptyState.text = getString(R.string.history_empty_all)
                    }

                    binding.tvHistoryEmptyState.isVisible = state.plans.isEmpty()
                    binding.rvOrderPlans.isVisible = state.plans.isNotEmpty()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val HISTORY_DATE_PICKER_TAG = "history_query_date_picker"
    }
}

package com.example.assignment_3_kyle_siwazalian.ui.planner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.assignment_3_kyle_siwazalian.R
import com.example.assignment_3_kyle_siwazalian.TacoBellApplication
import com.example.assignment_3_kyle_siwazalian.databinding.FragmentPlannerBinding
import com.example.assignment_3_kyle_siwazalian.util.CurrencyFormatter
import com.example.assignment_3_kyle_siwazalian.util.DateUtils
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Screen for entering a daily target cost, picking a date, selecting Taco Bell menu items
 * within budget, and saving the resulting order plan to Room.
 */
class PlannerFragment : Fragment() {

    private var _binding: FragmentPlannerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlannerViewModel by viewModels {
        val app = requireActivity().application as TacoBellApplication
        PlannerViewModel.Factory(app.repository)
    }

    private lateinit var plannerAdapter: PlannerMenuAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupControls()
        observeUiState()
        observeEvents()
    }

    private fun setupRecyclerView() {
        plannerAdapter = PlannerMenuAdapter(
            onIncrement = { item -> viewModel.incrementItem(item) },
            onDecrement = { item -> viewModel.decrementItem(item) }
        )
        binding.rvPlannerMenu.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = plannerAdapter
            itemAnimator = null
        }
    }

    private fun setupControls() {
        binding.etTargetBudget.doAfterTextChanged { editable ->
            viewModel.onBudgetTextChanged(editable?.toString().orEmpty())
        }

        binding.btnPickDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnClearSelection.setOnClickListener {
            viewModel.clearSelection()
        }

        binding.btnSavePlan.setOnClickListener {
            viewModel.saveOrderPlan()
        }
    }

    /**
     * Opens a MaterialDatePicker pre-initialized to the currently selected order date.
     */
    private fun showDatePicker() {
        val currentSelection = DateUtils.dateKeyToUtcMillis(viewModel.uiState.value.selectedDateKey)
            ?: MaterialDatePicker.todayInUtcMilliseconds()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.planner_date_picker_title)
            .setSelection(currentSelection)
            .build()

        picker.addOnPositiveButtonClickListener { utcMillis ->
            viewModel.onDateSelectedFromPicker(utcMillis)
        }
        picker.show(parentFragmentManager, DATE_PICKER_TAG)
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    private fun renderState(state: PlannerUiState) {
        binding.btnPickDate.text = DateUtils.formatDisplayDate(state.selectedDateKey)

        val totalStr = CurrencyFormatter.formatCents(state.totalCostCents)
        val budgetStr = CurrencyFormatter.formatCents(state.targetBudgetCents)
        binding.tvTotalVsBudget.text = getString(R.string.planner_total_format, totalStr, budgetStr)

        if (state.isOverBudget) {
            val overBy = CurrencyFormatter.formatCents(abs(state.remainingBudgetCents))
            binding.tvRemainingBudget.text = getString(R.string.planner_over_budget_format, overBy)
            binding.tvRemainingBudget.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.tb_error_red)
            )
            binding.progressBudget.setIndicatorColor(
                ContextCompat.getColor(requireContext(), R.color.tb_error_red)
            )
            binding.tilTargetBudget.error = getString(R.string.planner_error_over_budget)
        } else {
            val remainingStr = CurrencyFormatter.formatCents(state.remainingBudgetCents)
            binding.tvRemainingBudget.text = getString(R.string.planner_remaining_format, remainingStr)
            binding.tvRemainingBudget.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.tb_baja_teal)
            )
            binding.progressBudget.setIndicatorColor(
                ContextCompat.getColor(requireContext(), R.color.tb_purple)
            )
            binding.tilTargetBudget.error = if (state.targetBudgetCents <= 0) {
                getString(R.string.planner_error_invalid_budget)
            } else {
                null
            }
        }

        val progressPercent = if (state.targetBudgetCents > 0) {
            ((state.totalCostCents * 100L) / state.targetBudgetCents).toInt().coerceIn(0, 100)
        } else {
            0
        }
        binding.progressBudget.setProgress(progressPercent, true)

        plannerAdapter.submitList(state.menuRows)
        binding.tvPlannerEmptyMenu.isVisible = state.menuRows.isEmpty()
        binding.rvPlannerMenu.isVisible = state.menuRows.isNotEmpty()

        binding.btnClearSelection.isEnabled = state.hasSelectedItems
        binding.btnSavePlan.isEnabled = !state.isSaving && !state.isOverBudget
    }

    private fun observeEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    val message = when (event) {
                        is PlannerEvent.BudgetExceeded -> getString(
                            R.string.planner_error_item_exceeds_budget,
                            event.itemName,
                            CurrencyFormatter.formatCents(event.itemCostCents),
                            CurrencyFormatter.formatCents(event.remainingBudgetCents)
                        )
                        PlannerEvent.InvalidBudget ->
                            getString(R.string.planner_error_invalid_budget)
                        PlannerEvent.NoItemsSelected ->
                            getString(R.string.planner_error_no_items)
                        PlannerEvent.OverBudgetOnSave ->
                            getString(R.string.planner_error_over_budget)
                        is PlannerEvent.PlanSaved -> getString(
                            R.string.planner_saved_message,
                            DateUtils.formatDisplayDate(event.dateKey),
                            CurrencyFormatter.formatCents(event.totalCostCents)
                        )
                    }
                    Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val DATE_PICKER_TAG = "planner_date_picker"
    }
}

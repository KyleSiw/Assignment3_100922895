package com.example.assignment_3_kyle_siwazalian.ui.planner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.assignment_3_kyle_siwazalian.R
import com.example.assignment_3_kyle_siwazalian.TacoBellApplication
import com.example.assignment_3_kyle_siwazalian.databinding.FragmentPlannerBinding
import com.example.assignment_3_kyle_siwazalian.ui.SharedNavigationViewModel
import com.example.assignment_3_kyle_siwazalian.util.CurrencyFormatter
import com.example.assignment_3_kyle_siwazalian.util.DateUtils
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Screen for entering a daily target cost, picking a date, selecting Taco Bell menu items
 * within budget, and creating or updating saved order plans in Room.
 */
class PlannerFragment : Fragment() {

    private var _binding: FragmentPlannerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlannerViewModel by viewModels {
        val app = requireActivity().application as TacoBellApplication
        PlannerViewModel.Factory(app.repository)
    }

    private val sharedNavigationViewModel: SharedNavigationViewModel by activityViewModels()

    private lateinit var plannerAdapter: PlannerMenuAdapter
    private var isProgrammaticBudgetUpdate = false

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
        observePendingEditRequests()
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
            if (!isProgrammaticBudgetUpdate) {
                viewModel.onBudgetTextChanged(editable?.toString().orEmpty())
            }
        }

        binding.btnPickDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnClearSelection.setOnClickListener {
            viewModel.clearSelection()
        }

        binding.btnCancelEdit.setOnClickListener {
            viewModel.cancelEditing()
        }

        binding.btnSavePlan.setOnClickListener {
            viewModel.saveOrderPlan()
        }
    }

    /**
     * Listens for edit requests initiated from [com.example.assignment_3_kyle_siwazalian.ui.history.HistoryFragment].
     */
    private fun observePendingEditRequests() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                sharedNavigationViewModel.pendingEditPlanId.collect { planId ->
                    if (planId != null) {
                        viewModel.loadOrderPlanForEditing(planId)
                        sharedNavigationViewModel.consumePendingEditPlan()
                    }
                }
            }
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
        val formattedDate = DateUtils.formatDisplayDate(state.selectedDateKey)
        binding.btnPickDate.text = formattedDate

        binding.cardEditingBanner.isVisible = state.isEditing
        if (state.isEditing) {
            binding.tvEditingBanner.text = getString(R.string.planner_editing_banner, formattedDate)
            binding.btnSavePlan.setText(R.string.planner_update_button)
        } else {
            binding.btnSavePlan.setText(R.string.planner_save_button)
        }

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
                    when (event) {
                        is PlannerEvent.PlanLoadedForEdit -> {
                            isProgrammaticBudgetUpdate = true
                            binding.etTargetBudget.setText(
                                CurrencyFormatter.formatPlainDollars(event.targetBudgetCents)
                            )
                            isProgrammaticBudgetUpdate = false
                        }
                        is PlannerEvent.BudgetExceeded -> showSnackbar(
                            getString(
                                R.string.planner_error_item_exceeds_budget,
                                event.itemName,
                                CurrencyFormatter.formatCents(event.itemCostCents),
                                CurrencyFormatter.formatCents(event.remainingBudgetCents)
                            )
                        )
                        PlannerEvent.InvalidBudget ->
                            showSnackbar(getString(R.string.planner_error_invalid_budget))
                        PlannerEvent.NoItemsSelected ->
                            showSnackbar(getString(R.string.planner_error_no_items))
                        PlannerEvent.OverBudgetOnSave ->
                            showSnackbar(getString(R.string.planner_error_over_budget))
                        is PlannerEvent.PlanSaved -> showSnackbar(
                            getString(
                                R.string.planner_saved_message,
                                DateUtils.formatDisplayDate(event.dateKey),
                                CurrencyFormatter.formatCents(event.totalCostCents)
                            )
                        )
                        is PlannerEvent.PlanUpdated -> showSnackbar(
                            getString(
                                R.string.planner_updated_message,
                                DateUtils.formatDisplayDate(event.dateKey),
                                CurrencyFormatter.formatCents(event.totalCostCents)
                            )
                        )
                    }
                }
            }
        }
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val DATE_PICKER_TAG = "planner_date_picker"
    }
}

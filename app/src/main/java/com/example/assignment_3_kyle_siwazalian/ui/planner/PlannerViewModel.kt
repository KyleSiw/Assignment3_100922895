package com.example.assignment_3_kyle_siwazalian.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.assignment_3_kyle_siwazalian.data.TacoBellRepository
import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanItemEntity
import com.example.assignment_3_kyle_siwazalian.util.CurrencyFormatter
import com.example.assignment_3_kyle_siwazalian.util.DateUtils
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI row model pairing a [FoodItemEntity] with its selected quantity and budget eligibility.
 */
data class PlannerFoodRow(
    val item: FoodItemEntity,
    val quantity: Int,
    val canAddWithinBudget: Boolean
)

/**
 * Immutable UI state rendered by [PlannerFragment].
 */
data class PlannerUiState(
    val selectedDateKey: String = DateUtils.todayDateKey(),
    val targetBudgetCents: Int = DEFAULT_BUDGET_CENTS,
    val totalCostCents: Int = 0,
    val remainingBudgetCents: Int = DEFAULT_BUDGET_CENTS,
    val isOverBudget: Boolean = false,
    val isSaving: Boolean = false,
    val menuRows: List<PlannerFoodRow> = emptyList()
) {
    val hasSelectedItems: Boolean
        get() = menuRows.any { it.quantity > 0 }

    val canSave: Boolean
        get() = !isSaving && targetBudgetCents > 0 && hasSelectedItems && !isOverBudget

    companion object {
        const val DEFAULT_BUDGET_CENTS = 1500
    }
}

/**
 * One-off events emitted by [PlannerViewModel] for Snackbars and feedback.
 */
sealed interface PlannerEvent {
    data class BudgetExceeded(
        val itemName: String,
        val itemCostCents: Int,
        val remainingBudgetCents: Int
    ) : PlannerEvent

    data object InvalidBudget : PlannerEvent
    data object NoItemsSelected : PlannerEvent
    data object OverBudgetOnSave : PlannerEvent
    data class PlanSaved(
        val dateKey: String,
        val totalCostCents: Int
    ) : PlannerEvent
}

/**
 * Manages daily target budget, selected date, item quantities, budget enforcement, and saving order plans.
 */
class PlannerViewModel(
    private val repository: TacoBellRepository
) : ViewModel() {

    private val selectedDateKey = MutableStateFlow(DateUtils.todayDateKey())
    private val targetBudgetCents = MutableStateFlow(PlannerUiState.DEFAULT_BUDGET_CENTS)
    private val selectedQuantities = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val isSaving = MutableStateFlow(false)

    private val _events = Channel<PlannerEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<PlannerUiState> = combine(
        repository.observeAllFoodItems(),
        selectedDateKey,
        targetBudgetCents,
        selectedQuantities,
        isSaving
    ) { menuItems, dateKey, budgetCents, quantities, saving ->
        val totalCost = menuItems.sumOf { item ->
            val qty = quantities[item.id] ?: 0
            item.costCents * qty
        }
        val remaining = budgetCents - totalCost
        val rows = menuItems.map { item ->
            val qty = quantities[item.id] ?: 0
            val fits = budgetCents > 0 && (totalCost + item.costCents) <= budgetCents
            PlannerFoodRow(
                item = item,
                quantity = qty,
                canAddWithinBudget = fits
            )
        }
        PlannerUiState(
            selectedDateKey = dateKey,
            targetBudgetCents = budgetCents,
            totalCostCents = totalCost,
            remainingBudgetCents = remaining,
            isOverBudget = totalCost > budgetCents,
            isSaving = saving,
            menuRows = rows
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlannerUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureMenuSeeded()
        }
    }

    /**
     * Updates the daily target budget in cents from user text input.
     */
    fun onBudgetTextChanged(rawInput: String) {
        val parsedCents = CurrencyFormatter.parseDollarInputToCents(rawInput) ?: 0
        targetBudgetCents.value = parsedCents
    }

    /**
     * Updates the active order plan date from a `MaterialDatePicker` UTC timestamp.
     */
    fun onDateSelectedFromPicker(utcMillis: Long) {
        selectedDateKey.value = DateUtils.utcMillisToDateKey(utcMillis)
    }

    /**
     * Attempts to increment the quantity of [item] by 1, blocking the addition if it would exceed
     * the daily target budget.
     */
    fun incrementItem(item: FoodItemEntity) {
        val state = uiState.value
        if (state.targetBudgetCents <= 0) {
            _events.trySend(PlannerEvent.InvalidBudget)
            return
        }

        val projectedTotal = state.totalCostCents + item.costCents
        if (projectedTotal > state.targetBudgetCents) {
            _events.trySend(
                PlannerEvent.BudgetExceeded(
                    itemName = item.name,
                    itemCostCents = item.costCents,
                    remainingBudgetCents = maxOf(0, state.remainingBudgetCents)
                )
            )
            return
        }

        selectedQuantities.update { current ->
            val updated = current.toMutableMap()
            updated[item.id] = (updated[item.id] ?: 0) + 1
            updated
        }
    }

    /**
     * Decrements the quantity of [item] by 1, removing it from the map if quantity reaches 0.
     */
    fun decrementItem(item: FoodItemEntity) {
        selectedQuantities.update { current ->
            val currentQty = current[item.id] ?: 0
            if (currentQty <= 0) return@update current
            val updated = current.toMutableMap()
            if (currentQty == 1) {
                updated.remove(item.id)
            } else {
                updated[item.id] = currentQty - 1
            }
            updated
        }
    }

    /**
     * Clears all currently selected food items for the active draft order.
     */
    fun clearSelection() {
        selectedQuantities.value = emptyMap()
    }

    /**
     * Validates budget constraints and persists the selected order plan and date to Room.
     */
    fun saveOrderPlan() {
        val state = uiState.value
        if (state.isSaving) return

        if (state.targetBudgetCents <= 0) {
            _events.trySend(PlannerEvent.InvalidBudget)
            return
        }
        val selectedRows = state.menuRows.filter { it.quantity > 0 }
        if (selectedRows.isEmpty()) {
            _events.trySend(PlannerEvent.NoItemsSelected)
            return
        }
        if (state.totalCostCents > state.targetBudgetCents) {
            _events.trySend(PlannerEvent.OverBudgetOnSave)
            return
        }

        val planItems = selectedRows.map { row ->
            OrderPlanItemEntity(
                orderPlanId = 0L,
                foodItemId = row.item.id,
                itemName = row.item.name,
                unitCostCents = row.item.costCents,
                quantity = row.quantity
            )
        }

        viewModelScope.launch {
            isSaving.value = true
            try {
                repository.saveOrderPlan(
                    dateKey = state.selectedDateKey,
                    targetBudgetCents = state.targetBudgetCents,
                    items = planItems
                )
                selectedQuantities.value = emptyMap()
                _events.send(
                    PlannerEvent.PlanSaved(
                        dateKey = state.selectedDateKey,
                        totalCostCents = state.totalCostCents
                    )
                )
            } finally {
                isSaving.value = false
            }
        }
    }

    class Factory(private val repository: TacoBellRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PlannerViewModel::class.java)) {
                return PlannerViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

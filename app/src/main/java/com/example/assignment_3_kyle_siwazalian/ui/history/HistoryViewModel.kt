package com.example.assignment_3_kyle_siwazalian.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.assignment_3_kyle_siwazalian.data.TacoBellRepository
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanEntity
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanWithItems
import com.example.assignment_3_kyle_siwazalian.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Immutable UI state for [HistoryFragment], supporting date filtering and descending order history.
 */
data class HistoryUiState(
    val filterDateKey: String? = null,
    val plans: List<OrderPlanWithItems> = emptyList()
) {
    val isFiltered: Boolean
        get() = filterDateKey != null
}

/**
 * One-off events emitted by [HistoryViewModel] after mutating saved order plans.
 */
sealed interface HistoryEvent {
    data class PlanDeleted(val dateKey: String) : HistoryEvent
}

/**
 * ViewModel providing saved Taco Bell order plans ordered by date descending,
 * single-date lookups, and order plan deletion.
 */
class HistoryViewModel(
    private val repository: TacoBellRepository
) : ViewModel() {

    private val filterDateKey = MutableStateFlow<String?>(null)
    private val _events = Channel<HistoryEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val plansFlow = filterDateKey.flatMapLatest { dateKey ->
        if (dateKey == null) {
            repository.observeAllOrderPlansDescending()
        } else {
            repository.observeOrderPlansByDate(dateKey)
        }
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        filterDateKey,
        plansFlow
    ) { activeDateKey, plans ->
        HistoryUiState(
            filterDateKey = activeDateKey,
            plans = plans
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HistoryUiState()
    )

    /**
     * Filters the displayed order plans to the date selected in a `MaterialDatePicker`.
     */
    fun filterByDateFromPicker(utcMillis: Long) {
        filterDateKey.value = DateUtils.utcMillisToDateKey(utcMillis)
    }

    /**
     * Clears any active date filter so all order plans are shown ordered by date descending.
     */
    fun clearDateFilter() {
        filterDateKey.value = null
    }

    /**
     * Deletes the specified saved order plan (and its cascade-linked items) from Room.
     */
    fun deleteOrderPlan(plan: OrderPlanEntity) {
        viewModelScope.launch {
            repository.deleteOrderPlan(plan)
            _events.send(HistoryEvent.PlanDeleted(plan.dateKey))
        }
    }

    class Factory(private val repository: TacoBellRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
                return HistoryViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

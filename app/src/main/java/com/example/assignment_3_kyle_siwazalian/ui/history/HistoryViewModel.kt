package com.example.assignment_3_kyle_siwazalian.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.assignment_3_kyle_siwazalian.data.TacoBellRepository
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanWithItems
import com.example.assignment_3_kyle_siwazalian.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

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
 * ViewModel providing saved Taco Bell order plans ordered by date descending,
 * as well as single-date lookups via Room.
 */
class HistoryViewModel(
    private val repository: TacoBellRepository
) : ViewModel() {

    private val filterDateKey = MutableStateFlow<String?>(null)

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

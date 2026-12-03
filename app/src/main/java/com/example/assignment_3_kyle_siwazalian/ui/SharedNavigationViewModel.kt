package com.example.assignment_3_kyle_siwazalian.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Activity-scoped ViewModel coordinating order plan edit handoffs between
 * [com.example.assignment_3_kyle_siwazalian.ui.history.HistoryFragment] and
 * [com.example.assignment_3_kyle_siwazalian.ui.planner.PlannerFragment].
 */
class SharedNavigationViewModel : ViewModel() {

    private val _pendingEditPlanId = MutableStateFlow<Long?>(null)
    val pendingEditPlanId: StateFlow<Long?> = _pendingEditPlanId.asStateFlow()

    fun requestEditPlan(planId: Long) {
        _pendingEditPlanId.value = planId
    }

    fun consumePendingEditPlan() {
        _pendingEditPlanId.value = null
    }
}

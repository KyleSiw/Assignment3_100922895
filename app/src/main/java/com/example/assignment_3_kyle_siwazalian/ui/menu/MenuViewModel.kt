package com.example.assignment_3_kyle_siwazalian.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.assignment_3_kyle_siwazalian.data.TacoBellRepository
import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel exposing the persisted Taco Bell menu items from the local Room database.
 */
class MenuViewModel(
    private val repository: TacoBellRepository
) : ViewModel() {

    val foodItems: StateFlow<List<FoodItemEntity>> = repository.observeAllFoodItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.ensureMenuSeeded()
        }
    }

    class Factory(private val repository: TacoBellRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MenuViewModel::class.java)) {
                return MenuViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

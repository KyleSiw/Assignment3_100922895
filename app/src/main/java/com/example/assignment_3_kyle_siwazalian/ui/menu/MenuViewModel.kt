package com.example.assignment_3_kyle_siwazalian.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.assignment_3_kyle_siwazalian.data.TacoBellRepository
import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * One-off feedback events emitted after creating, updating, or deleting a menu item.
 */
sealed interface MenuEvent {
    data class ItemAdded(val name: String) : MenuEvent
    data class ItemUpdated(val name: String) : MenuEvent
    data class ItemDeleted(val name: String) : MenuEvent
}

/**
 * ViewModel exposing Taco Bell menu items and CRUD operations against the Room database.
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

    private val _events = Channel<MenuEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.ensureMenuSeeded()
        }
    }

    /**
     * Inserts a new Taco Bell menu item into the local database.
     */
    fun addFoodItem(name: String, category: String, costCents: Int) {
        val cleanName = name.trim()
        val cleanCategory = category.trim()
        viewModelScope.launch {
            repository.addFoodItem(cleanName, cleanCategory, costCents)
            _events.send(MenuEvent.ItemAdded(cleanName))
        }
    }

    /**
     * Updates an existing Taco Bell menu item's name, category, and cost.
     */
    fun updateFoodItem(existing: FoodItemEntity, name: String, category: String, costCents: Int) {
        val cleanName = name.trim()
        val cleanCategory = category.trim()
        viewModelScope.launch {
            repository.updateFoodItem(
                existing.copy(
                    name = cleanName,
                    category = cleanCategory,
                    costCents = costCents
                )
            )
            _events.send(MenuEvent.ItemUpdated(cleanName))
        }
    }

    /**
     * Deletes the specified Taco Bell menu item from the local database.
     */
    fun deleteFoodItem(item: FoodItemEntity) {
        viewModelScope.launch {
            repository.deleteFoodItem(item)
            _events.send(MenuEvent.ItemDeleted(item.name))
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

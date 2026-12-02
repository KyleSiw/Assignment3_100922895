package com.example.assignment_3_kyle_siwazalian.data

import android.content.Context
import androidx.core.content.edit
import com.example.assignment_3_kyle_siwazalian.data.local.MenuSeedData
import com.example.assignment_3_kyle_siwazalian.data.local.TacoBellDatabase
import com.example.assignment_3_kyle_siwazalian.data.local.dao.FoodItemDao
import com.example.assignment_3_kyle_siwazalian.data.local.dao.OrderPlanDao
import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanEntity
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanItemEntity
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanWithItems
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Single source of truth coordinating local Room database operations and initial menu seeding.
 */
class TacoBellRepository(
    context: Context,
    private val foodItemDao: FoodItemDao,
    private val orderPlanDao: OrderPlanDao
) {
    private val appContext = context.applicationContext
    private val seedPrefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val seedMutex = Mutex()

    /**
     * Streams all Taco Bell menu items sorted by category and item name.
     */
    fun observeAllFoodItems(): Flow<List<FoodItemEntity>> = foodItemDao.observeAllFoodItems()

    /**
     * Streams all saved order plans ordered by date descending (newest first).
     */
    fun observeAllOrderPlansDescending(): Flow<List<OrderPlanWithItems>> =
        orderPlanDao.observeAllOrderPlansDescending()

    /**
     * Streams saved order plans matching a specific `yyyy-MM-dd` date key.
     */
    fun observeOrderPlansByDate(dateKey: String): Flow<List<OrderPlanWithItems>> =
        orderPlanDao.observeOrderPlansByDate(dateKey)

    /**
     * Seeds the 24 default Taco Bell menu items on first install in a thread-safe manner.
     */
    suspend fun ensureMenuSeeded() {
        seedMutex.withLock {
            val alreadySeeded = seedPrefs.getBoolean(KEY_MENU_SEEDED, false)
            if (!alreadySeeded && foodItemDao.getFoodItemCount() == 0) {
                foodItemDao.insertAll(MenuSeedData.defaultTacoBellMenu())
            }
            if (!alreadySeeded) {
                seedPrefs.edit { putBoolean(KEY_MENU_SEEDED, true) }
            }
        }
    }

    suspend fun addFoodItem(name: String, category: String, costCents: Int): Long {
        return foodItemDao.insertFoodItem(
            FoodItemEntity(
                name = name.trim(),
                category = category.trim(),
                costCents = costCents
            )
        )
    }

    suspend fun updateFoodItem(item: FoodItemEntity) {
        foodItemDao.updateFoodItem(item)
    }

    suspend fun deleteFoodItem(item: FoodItemEntity) {
        foodItemDao.deleteFoodItem(item)
    }

    suspend fun saveOrderPlan(
        dateKey: String,
        targetBudgetCents: Int,
        items: List<OrderPlanItemEntity>
    ): Long {
        val totalCostCents = items.sumOf { it.unitCostCents * it.quantity }
        val plan = OrderPlanEntity(
            dateKey = dateKey,
            targetBudgetCents = targetBudgetCents,
            totalCostCents = totalCostCents
        )
        return orderPlanDao.saveOrderPlanWithItems(plan, items)
    }

    suspend fun updateOrderPlan(
        planId: Long,
        dateKey: String,
        targetBudgetCents: Int,
        items: List<OrderPlanItemEntity>
    ) {
        val totalCostCents = items.sumOf { it.unitCostCents * it.quantity }
        val plan = OrderPlanEntity(
            id = planId,
            dateKey = dateKey,
            targetBudgetCents = targetBudgetCents,
            totalCostCents = totalCostCents
        )
        orderPlanDao.updateOrderPlanWithItems(plan, items)
    }

    suspend fun deleteOrderPlan(plan: OrderPlanEntity) {
        orderPlanDao.deleteOrderPlan(plan)
    }

    suspend fun getOrderPlanById(planId: Long): OrderPlanWithItems? {
        return orderPlanDao.getOrderPlanWithItemsById(planId)
    }

    companion object {
        private const val PREFS_NAME = "taco_bell_seed_prefs"
        private const val KEY_MENU_SEEDED = "menu_seeded_v1"

        fun create(context: Context): TacoBellRepository {
            val db = TacoBellDatabase.getInstance(context)
            return TacoBellRepository(
                context = context,
                foodItemDao = db.foodItemDao(),
                orderPlanDao = db.orderPlanDao()
            )
        }
    }
}

package com.example.assignment_3_kyle_siwazalian.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanEntity
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanItemEntity
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanWithItems
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for saving, querying, updating, and deleting daily order plans.
 */
@Dao
interface OrderPlanDao {

    /**
     * Streams all order plans with their line items, sorted by date descending (newest first).
     */
    @Transaction
    @Query("SELECT * FROM order_plans ORDER BY dateKey DESC, id DESC")
    fun observeAllOrderPlansDescending(): Flow<List<OrderPlanWithItems>>

    /**
     * Streams all order plans matching the given ISO `yyyy-MM-dd` date.
     */
    @Transaction
    @Query("SELECT * FROM order_plans WHERE dateKey = :dateKey ORDER BY id DESC")
    fun observeOrderPlansByDate(dateKey: String): Flow<List<OrderPlanWithItems>>

    @Transaction
    @Query("SELECT * FROM order_plans WHERE id = :planId LIMIT 1")
    suspend fun getOrderPlanWithItemsById(planId: Long): OrderPlanWithItems?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderPlan(plan: OrderPlanEntity): Long

    @Update
    suspend fun updateOrderPlan(plan: OrderPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderPlanItems(items: List<OrderPlanItemEntity>)

    @Query("DELETE FROM order_plan_items WHERE orderPlanId = :orderPlanId")
    suspend fun deleteItemsForPlan(orderPlanId: Long)

    @Delete
    suspend fun deleteOrderPlan(plan: OrderPlanEntity)

    /**
     * Inserts a new order plan and all of its selected items in a single atomic transaction.
     */
    @Transaction
    suspend fun saveOrderPlanWithItems(
        plan: OrderPlanEntity,
        items: List<OrderPlanItemEntity>
    ): Long {
        val planId = insertOrderPlan(plan)
        val linkedItems = items.map { it.copy(orderPlanId = planId) }
        insertOrderPlanItems(linkedItems)
        return planId
    }

    /**
     * Updates an existing order plan and replaces its associated line items atomically.
     */
    @Transaction
    suspend fun updateOrderPlanWithItems(
        plan: OrderPlanEntity,
        items: List<OrderPlanItemEntity>
    ) {
        updateOrderPlan(plan)
        deleteItemsForPlan(plan.id)
        val linkedItems = items.map { it.copy(orderPlanId = plan.id) }
        insertOrderPlanItems(linkedItems)
    }
}

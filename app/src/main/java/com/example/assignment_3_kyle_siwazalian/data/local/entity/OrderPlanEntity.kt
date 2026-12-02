package com.example.assignment_3_kyle_siwazalian.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a saved daily Taco Bell order plan for a specific ISO date (`yyyy-MM-dd`).
 */
@Entity(tableName = "order_plans")
data class OrderPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateKey: String,
    val targetBudgetCents: Int,
    val totalCostCents: Int
)

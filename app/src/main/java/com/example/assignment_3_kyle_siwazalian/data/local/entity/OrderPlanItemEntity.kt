package com.example.assignment_3_kyle_siwazalian.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Stores a line item belonging to an [OrderPlanEntity], capturing name, unit price, and quantity.
 */
@Entity(
    tableName = "order_plan_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderPlanId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderPlanId"])]
)
data class OrderPlanItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val orderPlanId: Long,
    val foodItemId: Long?,
    val itemName: String,
    val unitCostCents: Int,
    val quantity: Int
)

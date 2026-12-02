package com.example.assignment_3_kyle_siwazalian.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Relational projection pairing an [OrderPlanEntity] with all of its [OrderPlanItemEntity] entries.
 */
data class OrderPlanWithItems(
    @Embedded
    val orderPlan: OrderPlanEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderPlanId"
    )
    val items: List<OrderPlanItemEntity>
)

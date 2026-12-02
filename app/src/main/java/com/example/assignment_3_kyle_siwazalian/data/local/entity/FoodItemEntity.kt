package com.example.assignment_3_kyle_siwazalian.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a Taco Bell menu item stored in the local Room database.
 * Costs are stored in integer cents to keep daily budget arithmetic exact.
 */
@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val category: String,
    val costCents: Int
)

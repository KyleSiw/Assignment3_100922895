package com.example.assignment_3_kyle_siwazalian.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for reading, seeding, and modifying Taco Bell menu items.
 */
@Dao
interface FoodItemDao {

    /**
     * Streams all menu items ordered alphabetically by category and then name.
     */
    @Query("SELECT * FROM food_items ORDER BY category ASC, name ASC")
    fun observeAllFoodItems(): Flow<List<FoodItemEntity>>

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun getFoodItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FoodItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItem(item: FoodItemEntity): Long

    @Update
    suspend fun updateFoodItem(item: FoodItemEntity)

    @Delete
    suspend fun deleteFoodItem(item: FoodItemEntity)
}

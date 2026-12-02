package com.example.assignment_3_kyle_siwazalian.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.assignment_3_kyle_siwazalian.data.local.dao.FoodItemDao
import com.example.assignment_3_kyle_siwazalian.data.local.dao.OrderPlanDao
import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanEntity
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanItemEntity

/**
 * Room database storing Taco Bell menu items and saved daily order plans.
 */
@Database(
    entities = [
        FoodItemEntity::class,
        OrderPlanEntity::class,
        OrderPlanItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TacoBellDatabase : RoomDatabase() {

    abstract fun foodItemDao(): FoodItemDao
    abstract fun orderPlanDao(): OrderPlanDao

    companion object {
        private const val DATABASE_NAME = "taco_bell_planner.db"

        @Volatile
        private var INSTANCE: TacoBellDatabase? = null

        /**
         * Returns the singleton [TacoBellDatabase] instance.
         */
        fun getInstance(context: Context): TacoBellDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TacoBellDatabase::class.java,
                    DATABASE_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}

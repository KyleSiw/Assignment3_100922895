package com.example.assignment_3_kyle_siwazalian.data.local

import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity

/**
 * Provides the initial 24 Taco Bell menu items seeded into the local database on first launch.
 */
object MenuSeedData {

    fun defaultTacoBellMenu(): List<FoodItemEntity> = listOf(
        // Tacos
        FoodItemEntity(name = "Crunchy Taco", category = "Tacos", costCents = 199),
        FoodItemEntity(name = "Crunchy Taco Supreme", category = "Tacos", costCents = 279),
        FoodItemEntity(name = "Soft Taco", category = "Tacos", costCents = 199),
        FoodItemEntity(name = "Soft Taco Supreme", category = "Tacos", costCents = 279),
        FoodItemEntity(name = "Doritos Locos Tacos", category = "Tacos", costCents = 289),
        FoodItemEntity(name = "Spicy Potato Soft Taco", category = "Tacos", costCents = 149),

        // Burritos
        FoodItemEntity(name = "Bean Burrito", category = "Burritos", costCents = 219),
        FoodItemEntity(name = "Beefy 5-Layer Burrito", category = "Burritos", costCents = 399),
        FoodItemEntity(name = "Cheesy Bean and Rice Burrito", category = "Burritos", costCents = 169),
        FoodItemEntity(name = "Burrito Supreme", category = "Burritos", costCents = 489),
        FoodItemEntity(name = "Grilled Cheese Burrito", category = "Burritos", costCents = 529),

        // Specialties
        FoodItemEntity(name = "Crunchwrap Supreme", category = "Specialties", costCents = 549),
        FoodItemEntity(name = "Cheesy Gordita Crunch", category = "Specialties", costCents = 519),
        FoodItemEntity(name = "Mexican Pizza", category = "Specialties", costCents = 559),
        FoodItemEntity(name = "Chalupa Supreme", category = "Specialties", costCents = 479),
        FoodItemEntity(name = "Nachos BellGrande", category = "Specialties", costCents = 619),

        // Quesadillas
        FoodItemEntity(name = "Chicken Quesadilla", category = "Quesadillas", costCents = 539),
        FoodItemEntity(name = "Cheese Quesadilla", category = "Quesadillas", costCents = 449),
        FoodItemEntity(name = "Classic Stacker", category = "Quesadillas", costCents = 249),

        // Sides & Sweets
        FoodItemEntity(name = "Cheesy Fiesta Potatoes", category = "Sides & Sweets", costCents = 259),
        FoodItemEntity(name = "Chips and Nacho Cheese Sauce", category = "Sides & Sweets", costCents = 229),
        FoodItemEntity(name = "Cinnamon Twists", category = "Sides & Sweets", costCents = 139),
        FoodItemEntity(name = "Cinnabon Delights (2 Pack)", category = "Sides & Sweets", costCents = 219),

        // Drinks
        FoodItemEntity(name = "Mountain Dew Baja Blast", category = "Drinks", costCents = 279)
    )
}

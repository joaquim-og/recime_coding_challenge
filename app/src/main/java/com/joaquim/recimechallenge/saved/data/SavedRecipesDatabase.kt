package com.joaquim.recimechallenge.saved.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [SavedRecipeEntity::class], version = 1)
abstract class SavedRecipesDatabase : RoomDatabase() {
    abstract fun savedRecipeDao(): SavedRecipeDao
}

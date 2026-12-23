package com.joaquim.recimechallenge.saved.data.di

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.joaquim.recimechallenge.saved.data.RoomSavedRecipeRepository
import com.joaquim.recimechallenge.saved.data.SavedRecipesDatabase
import com.joaquim.recimechallenge.saved.domain.SavedRecipeRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private const val SAVED_RECIPES_DATABASE_NAME = "saved_recipes.db"

val savedRecipesDataModule =
    module {
        single {
            Room
                .databaseBuilder<SavedRecipesDatabase>(androidContext(), SAVED_RECIPES_DATABASE_NAME)
                .setDriver(AndroidSQLiteDriver())
                .build()
        }
        single<SavedRecipeRepository> { RoomSavedRecipeRepository(get<SavedRecipesDatabase>().savedRecipeDao()) }
    }

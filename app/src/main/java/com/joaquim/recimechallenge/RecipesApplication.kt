package com.joaquim.recimechallenge

import android.app.Application
import com.joaquim.recimechallenge.core.data.di.coreDataModule
import com.joaquim.recimechallenge.recipes.data.di.recipesDataModule
import com.joaquim.recimechallenge.recipes.presentation.di.recipesPresentationModule
import com.joaquim.recimechallenge.saved.data.di.savedRecipesDataModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RecipesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@RecipesApplication)
            modules(coreDataModule, recipesDataModule, savedRecipesDataModule, recipesPresentationModule)
        }
    }
}

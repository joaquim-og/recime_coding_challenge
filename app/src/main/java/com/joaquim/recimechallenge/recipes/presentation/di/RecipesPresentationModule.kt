package com.joaquim.recimechallenge.recipes.presentation.di

import com.joaquim.recimechallenge.recipes.presentation.detail.RecipeDetailViewModel
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val recipesPresentationModule =
    module {
        viewModelOf(::RecipeListViewModel)
        viewModelOf(::RecipeDetailViewModel)
    }

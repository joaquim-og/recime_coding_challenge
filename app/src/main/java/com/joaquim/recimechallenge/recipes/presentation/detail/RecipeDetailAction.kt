package com.joaquim.recimechallenge.recipes.presentation.detail

sealed interface RecipeDetailAction {
    data object OnRetry : RecipeDetailAction

    data object OnBackClick : RecipeDetailAction

    data object OnToggleSave : RecipeDetailAction
}

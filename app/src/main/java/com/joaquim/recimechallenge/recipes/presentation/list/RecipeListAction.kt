package com.joaquim.recimechallenge.recipes.presentation.list

sealed interface RecipeListAction {
    data object OnRetry : RecipeListAction
}

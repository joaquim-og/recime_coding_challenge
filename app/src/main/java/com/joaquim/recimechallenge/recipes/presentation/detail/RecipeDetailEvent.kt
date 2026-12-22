package com.joaquim.recimechallenge.recipes.presentation.detail

sealed interface RecipeDetailEvent {
    data object NavigateBack : RecipeDetailEvent
}

package com.joaquim.recimechallenge.recipes.presentation.list

sealed interface RecipeListEvent {
    data class OpenRecipe(val id: String) : RecipeListEvent
}

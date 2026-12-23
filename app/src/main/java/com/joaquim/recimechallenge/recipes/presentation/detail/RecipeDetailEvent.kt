package com.joaquim.recimechallenge.recipes.presentation.detail

import com.joaquim.recimechallenge.core.presentation.UiText

sealed interface RecipeDetailEvent {
    data object NavigateBack : RecipeDetailEvent

    data class ShowMessage(val message: UiText) : RecipeDetailEvent
}

package com.joaquim.recimechallenge.recipes.presentation.list

import com.joaquim.recimechallenge.core.presentation.MessageUi
import com.joaquim.recimechallenge.recipes.presentation.model.RecipeCardUi

data class RecipeListState(
    val recipes: List<RecipeCardUi> = emptyList(),
    val isLoading: Boolean = true,
    val message: MessageUi<RecipeListAction>? = null,
)

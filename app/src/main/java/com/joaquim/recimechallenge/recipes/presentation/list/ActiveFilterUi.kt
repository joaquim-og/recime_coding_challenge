package com.joaquim.recimechallenge.recipes.presentation.list

import com.joaquim.recimechallenge.core.presentation.UiText

data class ActiveFilterUi(
    val label: UiText,
    val onRemove: RecipeListAction,
)

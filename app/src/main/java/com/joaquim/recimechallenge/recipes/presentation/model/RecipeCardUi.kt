package com.joaquim.recimechallenge.recipes.presentation.model

import com.joaquim.recimechallenge.core.presentation.UiText

data class RecipeCardUi(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val servingsLabel: UiText,
    val dietaryLabels: List<UiText>,
    val isSelected: Boolean = false,
    val isSaved: Boolean = false,
)

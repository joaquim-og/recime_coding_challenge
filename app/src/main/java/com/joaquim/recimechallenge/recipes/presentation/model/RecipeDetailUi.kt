package com.joaquim.recimechallenge.recipes.presentation.model

import com.joaquim.recimechallenge.core.presentation.UiText

data class RecipeDetailUi(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val imageDescription: UiText?,
    val servingsLabel: UiText,
    val dietaryLabels: List<UiText>,
    val ingredients: List<IngredientUi>,
    val steps: List<RecipeStepUi>,
)

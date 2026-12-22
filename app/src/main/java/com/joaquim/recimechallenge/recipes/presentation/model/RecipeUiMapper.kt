package com.joaquim.recimechallenge.recipes.presentation.model

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.recipes.domain.Recipe

fun Recipe.toRecipeCardUi(): RecipeCardUi = RecipeCardUi(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    servingsLabel = UiText.StringResource(R.string.recipe_serves, listOf(servings)),
    dietaryLabels = dietaryAttributes.map { it.label() },
)

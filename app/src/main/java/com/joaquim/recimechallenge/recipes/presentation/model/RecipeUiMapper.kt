package com.joaquim.recimechallenge.recipes.presentation.model

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.recipes.domain.Recipe

fun Recipe.toRecipeCardUi(isSelected: Boolean = false): RecipeCardUi = RecipeCardUi(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    servingsLabel = UiText.StringResource(R.string.recipe_serves, listOf(servings)),
    dietaryLabels = dietaryAttributes.map { it.label() },
    isSelected = isSelected,
)

fun Recipe.toRecipeDetailUi(): RecipeDetailUi = RecipeDetailUi(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    imageDescription = imageUrl?.let { UiText.StringResource(R.string.recipe_photo_description, listOf(title)) },
    servingsLabel = UiText.StringResource(R.string.recipe_serves, listOf(servings)),
    dietaryLabels = dietaryAttributes.map { it.label() },
    ingredients = ingredients.map { IngredientUi(quantity = it.quantity, name = it.name) },
    steps = instructions.mapIndexed { index, step -> RecipeStepUi(number = (index + 1).toString(), text = step) },
)

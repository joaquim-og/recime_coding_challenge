package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.recipes.presentation.model.RecipeDetailUi

val shakshukaDetail =
    RecipeDetailUi(
        id = shakshuka.id,
        title = shakshuka.title,
        description = shakshuka.description,
        imageUrl = null,
        imageDescription = null,
        servingsLabel = UiText.StringResource(R.string.recipe_serves, listOf(shakshuka.servings)),
        dietaryLabels = shakshukaCard.dietaryLabels,
        ingredients = shakshuka.ingredients.map {
            UiText.StringResource(R.string.recipe_ingredient_line, listOf(it.quantity, it.name))
        },
        steps = listOf(
            UiText.StringResource(R.string.recipe_step, listOf(1, shakshuka.instructions.first())),
            UiText.StringResource(R.string.recipe_step, listOf(2, shakshuka.instructions.last())),
        ),
    )

val roastChickenDetail =
    RecipeDetailUi(
        id = roastChicken.id,
        title = roastChicken.title,
        description = roastChicken.description,
        imageUrl = roastChicken.imageUrl,
        imageDescription = UiText.StringResource(R.string.recipe_photo_description, listOf(roastChicken.title)),
        servingsLabel = UiText.StringResource(R.string.recipe_serves, listOf(roastChicken.servings)),
        dietaryLabels = listOf(
            UiText.StringResource(R.string.dietary_gluten_free),
            UiText.StringResource(R.string.dietary_dairy_free),
        ),
        ingredients = listOf(wholeChicken, garlicCloves, lemon).map {
            UiText.StringResource(R.string.recipe_ingredient_line, listOf(it.quantity, it.name))
        },
        steps = listOf(UiText.StringResource(R.string.recipe_step, listOf(1, roastChicken.instructions.first()))),
    )

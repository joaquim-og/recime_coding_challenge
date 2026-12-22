package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.recipes.presentation.model.RecipeCardUi

val shakshukaCard =
    RecipeCardUi(
        id = shakshuka.id,
        title = shakshuka.title,
        description = shakshuka.description,
        imageUrl = shakshuka.imageUrl,
        servingsLabel = UiText.StringResource(R.string.recipe_serves, listOf(shakshuka.servings)),
        dietaryLabels = listOf(
            UiText.StringResource(R.string.dietary_vegetarian),
            UiText.StringResource(R.string.dietary_gluten_free),
        ),
    )

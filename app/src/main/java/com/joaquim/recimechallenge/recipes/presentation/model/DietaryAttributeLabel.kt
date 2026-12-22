package com.joaquim.recimechallenge.recipes.presentation.model

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.recipes.domain.DietaryAttribute

fun DietaryAttribute.label(): UiText = UiText.StringResource(
    when (this) {
        DietaryAttribute.VEGETARIAN -> R.string.dietary_vegetarian
        DietaryAttribute.VEGAN -> R.string.dietary_vegan
        DietaryAttribute.GLUTEN_FREE -> R.string.dietary_gluten_free
        DietaryAttribute.DAIRY_FREE -> R.string.dietary_dairy_free
    },
)

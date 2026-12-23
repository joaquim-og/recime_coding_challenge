package com.joaquim.recimechallenge.recipes.presentation.detail

import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.core.presentation.MessageUi
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.presentation.model.RecipeDetailUi
import com.joaquim.recimechallenge.recipes.presentation.model.toRecipeDetailUi

data class RecipeDetailState(
    val recipe: RecipeDetailUi? = null,
    val isLoading: Boolean = true,
    val message: MessageUi<RecipeDetailAction>? = null,
    val isSaved: Boolean = false,
)

internal fun Result<Recipe, DataError.Network>.toRecipeDetailState(): RecipeDetailState = when (this) {
    is Result.Success -> RecipeDetailState(recipe = data.toRecipeDetailUi(), isLoading = false)
    is Result.Error -> RecipeDetailState(isLoading = false, message = error.toRecipeDetailMessage())
}

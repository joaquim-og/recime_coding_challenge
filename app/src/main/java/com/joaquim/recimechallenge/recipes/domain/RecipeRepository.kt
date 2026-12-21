package com.joaquim.recimechallenge.recipes.domain

import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result

interface RecipeRepository {
    suspend fun search(query: RecipeQuery): Result<List<Recipe>, DataError.Network>

    suspend fun getRecipe(id: String): Result<Recipe, DataError.Network>
}

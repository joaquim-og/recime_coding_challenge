package com.joaquim.recimechallenge.recipes.presentation

import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.domain.RecipeRepository
import com.joaquim.recimechallenge.testdata.testRecipes
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.yield

class FakeRecipeRepository : RecipeRepository {
    var searchResult: Result<List<Recipe>, DataError.Network> = Result.Success(testRecipes)

    var searchGate: CompletableDeferred<Unit>? = null

    val searchQueries = mutableListOf<RecipeQuery>()

    override suspend fun search(query: RecipeQuery): Result<List<Recipe>, DataError.Network> {
        searchQueries += query
        val result = searchResult
        searchGate?.await() ?: yield()
        return result
    }

    override suspend fun getRecipe(id: String): Result<Recipe, DataError.Network> = testRecipes.find { it.id == id }?.let { Result.Success(it) }
        ?: Result.Error(DataError.Network.NOT_FOUND)
}

package com.joaquim.recimechallenge.recipes.data

import com.joaquim.recimechallenge.core.data.safeCall
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.core.domain.map
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.domain.RecipeRepository
import com.joaquim.recimechallenge.recipes.domain.toQueryParameters
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.http.appendPathSegments

class KtorRecipeRepository(
    private val client: HttpClient,
) : RecipeRepository {
    override suspend fun search(query: RecipeQuery): Result<List<Recipe>, DataError.Network> = safeCall<RecipesResponseDto> {
        client.get {
            url {
                appendPathSegments(RECIPES_PATH, SEARCH_PATH)
                query.toQueryParameters()
                    .forEach { (name, value) -> parameters.append(name, value) }
            }
        }
    }.map { response -> response.recipes.map { it.toRecipe() } }

    override suspend fun getRecipe(id: String): Result<Recipe, DataError.Network> = safeCall<RecipeDto> {
        client.get { url { appendPathSegments(RECIPES_PATH, id, encodeSlash = true) } }
    }.map { it.toRecipe() }
}

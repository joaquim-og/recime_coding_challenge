package com.joaquim.recimechallenge.recipes.data.mock

import com.joaquim.recimechallenge.core.data.AppJson
import com.joaquim.recimechallenge.core.data.AssetReader
import com.joaquim.recimechallenge.recipes.data.RECIPES_PATH
import com.joaquim.recimechallenge.recipes.data.RecipesResponseDto
import com.joaquim.recimechallenge.recipes.data.SEARCH_PATH
import com.joaquim.recimechallenge.recipes.data.toRecipe
import com.joaquim.recimechallenge.recipes.data.toRecipeDto
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.matches
import com.joaquim.recimechallenge.recipes.domain.parseRecipeQuery
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.headersOf
import io.ktor.util.toMap
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlin.time.Duration.Companion.milliseconds

private const val DEFAULT_LATENCY_MILLIS = 300L
internal const val CATALOG_ASSET_PATH = "recipes.json"
private const val RECIPE_ROUTE_SEGMENT_COUNT = 2

private val jsonHeaders = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

fun buildMockRecipeEngine(
    assets: AssetReader,
    latencyMillis: Long = DEFAULT_LATENCY_MILLIS,
): HttpClientEngine {
    val catalog = lazy {
        AppJson
            .decodeFromString<RecipesResponseDto>(assets.read(CATALOG_ASSET_PATH))
            .recipes
            .map { it.toRecipe() }
    }
    return MockEngine { request ->
        delay(latencyMillis.milliseconds)
        val recipes = catalog.valueOrNull() ?: return@MockEngine respondError(HttpStatusCode.InternalServerError)
        val segments = request.url.segments
        if (segments.size != RECIPE_ROUTE_SEGMENT_COUNT) return@MockEngine respondError(HttpStatusCode.NotFound)
        val (resource, id) = segments
        when {
            resource != RECIPES_PATH -> respondError(HttpStatusCode.NotFound)
            id == SEARCH_PATH -> respondSearch(recipes, request.url.parameters)
            else -> respondRecipe(recipes, id)
        }
    }
}

private suspend fun Lazy<List<Recipe>>.valueOrNull(): List<Recipe>? = try {
    value
} catch (e: Exception) {
    currentCoroutineContext().ensureActive()
    null
}

private fun MockRequestHandleScope.respondSearch(
    recipes: List<Recipe>,
    parameters: Parameters,
): HttpResponseData {
    val query = parseRecipeQuery(parameters.toMap()) ?: return respondError(HttpStatusCode.BadRequest)
    val matching = recipes.filter { it.matches(query) }
    return respondJson(AppJson.encodeToString(RecipesResponseDto(matching.map { it.toRecipeDto() })))
}

private fun MockRequestHandleScope.respondRecipe(
    recipes: List<Recipe>,
    id: String,
): HttpResponseData {
    val recipe = recipes.firstOrNull { it.id == id } ?: return respondError(HttpStatusCode.NotFound)
    return respondJson(AppJson.encodeToString(recipe.toRecipeDto()))
}

private fun MockRequestHandleScope.respondJson(body: String): HttpResponseData = respond(body, HttpStatusCode.OK, jsonHeaders)

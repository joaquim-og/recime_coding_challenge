package com.joaquim.recimechallenge.recipes.data

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.joaquim.recimechallenge.core.data.AppJson
import com.joaquim.recimechallenge.core.data.buildHttpClient
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.recipes.domain.INCLUDE_PARAM
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.domain.VEGETARIAN_PARAM
import com.joaquim.recimechallenge.testdata.INCOMPLETE_CATALOG_JSON
import com.joaquim.recimechallenge.testdata.MALFORMED_JSON
import com.joaquim.recimechallenge.testdata.RECIPE_ID_WITH_SLASH
import com.joaquim.recimechallenge.testdata.garlic
import com.joaquim.recimechallenge.testdata.readTestResource
import com.joaquim.recimechallenge.testdata.shakshuka
import com.joaquim.recimechallenge.testdata.testCatalogJson
import com.joaquim.recimechallenge.testdata.testRecipes
import com.joaquim.recimechallenge.testdata.wholeChicken
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.junit.Test

class KtorRecipeRepositoryTest {
    @Test
    fun `search maps the response to domain, dropping unknown dietary values and fields`() = runTest {
        val repository = repository { respondJson(testCatalogJson) }

        assertThat(repository.search(RecipeQuery())).isEqualTo(Result.Success(testRecipes))
    }

    @Test
    fun `getRecipe maps the response to domain`() = runTest {
        val repository = repository { respondJson(wireJson(shakshuka)) }

        assertThat(repository.getRecipe(shakshuka.id)).isEqualTo(Result.Success(shakshuka))
    }

    @Test
    fun `search calls the search route with the query parameters`() = runTest {
        val query = RecipeQuery(vegetarian = true, includeIngredients = listOf(garlic.name, wholeChicken.name))
        lateinit var request: HttpRequestData
        val repository =
            repository {
                request = it
                respondJson(testCatalogJson)
            }

        repository.search(query)

        assertThat(request.url.segments).containsExactly(RECIPES_PATH, SEARCH_PATH)
        assertThat(request.url.parameters[VEGETARIAN_PARAM]).isEqualTo(query.vegetarian.toString())
        assertThat(request.url.parameters.getAll(INCLUDE_PARAM)).isEqualTo(query.includeIngredients)
    }

    @Test
    fun `getRecipe keeps an id with a slash in one path segment`() = runTest {
        lateinit var request: HttpRequestData
        val repository =
            repository {
                request = it
                respondJson(wireJson(shakshuka))
            }

        repository.getRecipe(RECIPE_ID_WITH_SLASH)

        assertThat(request.url.segments).containsExactly(RECIPES_PATH, RECIPE_ID_WITH_SLASH)
    }

    @Test
    fun `error statuses map to their typed errors`() = runTest {
        val expected =
            mapOf(
                HttpStatusCode.BadRequest to DataError.Network.BAD_REQUEST,
                HttpStatusCode.NotFound to DataError.Network.NOT_FOUND,
                HttpStatusCode.InternalServerError to DataError.Network.SERVER_ERROR,
                HttpStatusCode.ServiceUnavailable to DataError.Network.SERVER_ERROR,
                HttpStatusCode.Forbidden to DataError.Network.UNKNOWN,
            )

        expected.forEach { (status, error) ->
            val repository = repository { respondError(status) }

            assertThat(repository.search(RecipeQuery()), status.toString()).isEqualTo(Result.Error(error))
            assertThat(repository.getRecipe(shakshuka.id), status.toString()).isEqualTo(Result.Error(error))
        }
    }

    @Test
    fun `malformed or incomplete JSON maps to SERIALIZATION`() = runTest {
        listOf(MALFORMED_JSON, INCOMPLETE_CATALOG_JSON).forEach { resource ->
            val repository = repository { respondJson(readTestResource(resource)) }

            assertThat(repository.search(RecipeQuery()), resource).isEqualTo(Result.Error(DataError.Network.SERIALIZATION))
        }
    }

    @Test
    fun `an IO failure maps to NO_CONNECTION`() = runTest {
        val repository = repository { throw IOException() }

        assertThat(repository.search(RecipeQuery())).isEqualTo(Result.Error(DataError.Network.NO_CONNECTION))
    }

    @Test
    fun `any other failure maps to UNKNOWN`() = runTest {
        val repository = repository { throw IllegalStateException() }

        assertThat(repository.getRecipe(shakshuka.id)).isEqualTo(Result.Error(DataError.Network.UNKNOWN))
    }

    @Test
    fun `cancellation propagates instead of becoming a Result`() = runTest {
        val requestStarted = CompletableDeferred<Unit>()
        val repository =
            repository {
                requestStarted.complete(Unit)
                awaitCancellation()
            }
        var result: Result<List<Recipe>, DataError.Network>? = null

        val call = launch { result = repository.search(RecipeQuery()) }
        requestStarted.await()
        call.cancelAndJoin()

        assertThat(result).isNull()
    }

    private fun repository(handler: MockRequestHandler) = KtorRecipeRepository(buildHttpClient(MockEngine(handler)))

    private fun wireJson(recipe: Recipe): String {
        val catalog = AppJson.decodeFromString<RecipesResponseDto>(testCatalogJson)
        return AppJson.encodeToString(catalog.recipes.first { it.id == recipe.id })
    }

    private fun MockRequestHandleScope.respondJson(body: String): HttpResponseData = respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
}

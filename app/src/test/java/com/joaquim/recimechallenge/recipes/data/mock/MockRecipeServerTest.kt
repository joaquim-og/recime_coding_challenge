package com.joaquim.recimechallenge.recipes.data.mock

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.joaquim.recimechallenge.core.data.AssetReader
import com.joaquim.recimechallenge.core.data.buildHttpClient
import com.joaquim.recimechallenge.recipes.data.RECIPES_PATH
import com.joaquim.recimechallenge.recipes.data.RecipeDto
import com.joaquim.recimechallenge.recipes.data.RecipesResponseDto
import com.joaquim.recimechallenge.recipes.data.SEARCH_PATH
import com.joaquim.recimechallenge.recipes.data.toRecipe
import com.joaquim.recimechallenge.recipes.domain.EXCLUDE_PARAM
import com.joaquim.recimechallenge.recipes.domain.INCLUDE_PARAM
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.SERVINGS_PARAM
import com.joaquim.recimechallenge.recipes.domain.TEXT_PARAM
import com.joaquim.recimechallenge.recipes.domain.VEGETARIAN_PARAM
import com.joaquim.recimechallenge.testdata.MALFORMED_JSON
import com.joaquim.recimechallenge.testdata.UNKNOWN_RECIPE_ID
import com.joaquim.recimechallenge.testdata.UNKNOWN_RESOURCE
import com.joaquim.recimechallenge.testdata.garlic
import com.joaquim.recimechallenge.testdata.invalidServingsValues
import com.joaquim.recimechallenge.testdata.invalidVegetarianValues
import com.joaquim.recimechallenge.testdata.lentilSoup
import com.joaquim.recimechallenge.testdata.peanuts
import com.joaquim.recimechallenge.testdata.readTestResource
import com.joaquim.recimechallenge.testdata.roastChicken
import com.joaquim.recimechallenge.testdata.shakshuka
import com.joaquim.recimechallenge.testdata.testCatalogJson
import com.joaquim.recimechallenge.testdata.testRecipes
import com.joaquim.recimechallenge.testdata.unknownParameter
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.appendPathSegments
import io.ktor.http.contentType
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.junit.Test

class MockRecipeServerTest {
    private val client = client { testCatalogJson }

    @Test
    fun `search without parameters returns the catalog in file order as JSON`() = runTest {
        val response = client.search()

        assertThat(response.status).isEqualTo(HttpStatusCode.OK)
        assertThat(response.contentType()).isEqualTo(ContentType.Application.Json)
        assertThat(response.recipes()).isEqualTo(testRecipes)
    }

    @Test
    fun `search applies every supplied filter`() = runTest {
        val response =
            client.search(
                TEXT_PARAM to lentilSoup.title.uppercase(),
                VEGETARIAN_PARAM to true.toString(),
                SERVINGS_PARAM to lentilSoup.servings.toString(),
                INCLUDE_PARAM to garlic.name,
                EXCLUDE_PARAM to peanuts.name,
            )

        assertThat(response.recipes()).containsExactly(lentilSoup)
    }

    @Test
    fun `search ignores unknown parameters`() = runTest {
        assertThat(client.search(unknownParameter).recipes()).isEqualTo(testRecipes)
    }

    @Test
    fun `search with the same term included and excluded is an empty 200`() = runTest {
        val response = client.search(INCLUDE_PARAM to garlic.name, EXCLUDE_PARAM to garlic.name)

        assertThat(response.status).isEqualTo(HttpStatusCode.OK)
        assertThat(response.recipes()).isEmpty()
    }

    @Test
    fun `search with invalid parameters answers 400`() = runTest {
        val invalid = invalidVegetarianValues.map { VEGETARIAN_PARAM to it } + invalidServingsValues.map { SERVINGS_PARAM to it }

        invalid.forEach { parameter ->
            assertThat(client.search(parameter).status, parameter.toString()).isEqualTo(HttpStatusCode.BadRequest)
        }
    }

    @Test
    fun `recipe by id answers 200 with that recipe`() = runTest {
        val response = client.getPath(RECIPES_PATH, roastChicken.id)

        assertThat(response.status).isEqualTo(HttpStatusCode.OK)
        assertThat(response.body<RecipeDto>().toRecipe()).isEqualTo(roastChicken)
    }

    @Test
    fun `recipe by unknown id answers 404`() = runTest {
        assertThat(client.getPath(RECIPES_PATH, UNKNOWN_RECIPE_ID).status).isEqualTo(HttpStatusCode.NotFound)
    }

    @Test
    fun `unknown paths answer 404`() = runTest {
        val paths =
            listOf(
                listOf(UNKNOWN_RESOURCE),
                listOf(RECIPES_PATH),
                listOf(RECIPES_PATH, shakshuka.id, shakshuka.id),
                listOf(UNKNOWN_RESOURCE, SEARCH_PATH),
            )

        paths.forEach { path ->
            assertThat(client.getPath(*path.toTypedArray()).status, path.toString()).isEqualTo(HttpStatusCode.NotFound)
        }
    }

    @Test
    fun `unreadable catalog answers 500`() = runTest {
        val unreadable = client { throw IOException() }

        assertThat(unreadable.search().status).isEqualTo(HttpStatusCode.InternalServerError)
    }

    @Test
    fun `malformed catalog answers 500`() = runTest {
        val malformed = client { readTestResource(MALFORMED_JSON) }

        assertThat(malformed.search().status).isEqualTo(HttpStatusCode.InternalServerError)
    }

    @Test
    fun `catalog is read once across requests`() = runTest {
        var reads = 0
        val counting =
            client {
                reads++
                testCatalogJson
            }

        counting.search()
        counting.getPath(RECIPES_PATH, shakshuka.id)

        assertThat(reads).isEqualTo(1)
    }

    private fun client(assets: AssetReader): HttpClient = buildHttpClient(buildMockRecipeEngine(assets, latencyMillis = 0))

    private suspend fun HttpClient.search(vararg parameters: Pair<String, String>): HttpResponse = get {
        url {
            appendPathSegments(RECIPES_PATH, SEARCH_PATH)
            parameters.forEach { (name, value) -> this.parameters.append(name, value) }
        }
    }

    private suspend fun HttpClient.getPath(vararg segments: String): HttpResponse = get { url { appendPathSegments(*segments) } }

    private suspend fun HttpResponse.recipes(): List<Recipe> = body<RecipesResponseDto>().recipes.map { it.toRecipe() }
}

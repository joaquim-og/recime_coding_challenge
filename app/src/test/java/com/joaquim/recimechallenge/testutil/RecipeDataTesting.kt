package com.joaquim.recimechallenge.testutil

import com.joaquim.recimechallenge.core.data.AssetReader
import com.joaquim.recimechallenge.core.data.buildHttpClient
import com.joaquim.recimechallenge.recipes.data.KtorRecipeRepository
import com.joaquim.recimechallenge.recipes.data.RECIPES_PATH
import com.joaquim.recimechallenge.recipes.data.RecipesResponseDto
import com.joaquim.recimechallenge.recipes.data.SEARCH_PATH
import com.joaquim.recimechallenge.recipes.data.mock.buildMockRecipeEngine
import com.joaquim.recimechallenge.recipes.data.toRecipe
import com.joaquim.recimechallenge.recipes.domain.Recipe
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.appendPathSegments
import io.ktor.http.headersOf

fun recipeRepository(handler: MockRequestHandler) = KtorRecipeRepository(buildHttpClient(MockEngine(handler)))

fun MockRequestHandleScope.respondJson(body: String): HttpResponseData = respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))

fun mockServerClient(assets: AssetReader): HttpClient = buildHttpClient(buildMockRecipeEngine(assets, latencyMillis = 0))

suspend fun HttpClient.search(vararg parameters: Pair<String, String>): HttpResponse = get {
    url {
        appendPathSegments(RECIPES_PATH, SEARCH_PATH)
        parameters.forEach { (name, value) -> this.parameters.append(name, value) }
    }
}

suspend fun HttpClient.getPath(vararg segments: String): HttpResponse = get { url { appendPathSegments(*segments) } }

suspend fun HttpResponse.recipes(): List<Recipe> = body<RecipesResponseDto>().recipes.map { it.toRecipe() }

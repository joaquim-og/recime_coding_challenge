package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.core.data.AppJson
import com.joaquim.recimechallenge.recipes.data.RecipesResponseDto
import com.joaquim.recimechallenge.recipes.domain.Recipe

const val TEST_CATALOG_JSON = "test_recipes.json"
const val MALFORMED_JSON = "malformed.json"
const val INCOMPLETE_CATALOG_JSON = "incomplete_recipes.json"

fun readTestResource(name: String): String = checkNotNull(ClassLoader.getSystemResource(name)) { name }.readText()

val testCatalogJson = readTestResource(TEST_CATALOG_JSON)

fun wireJson(recipe: Recipe): String {
    val catalog = AppJson.decodeFromString<RecipesResponseDto>(testCatalogJson)
    return AppJson.encodeToString(catalog.recipes.first { it.id == recipe.id })
}

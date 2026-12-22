package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.core.data.AppJson
import com.joaquim.recimechallenge.recipes.data.RecipesResponseDto
import com.joaquim.recimechallenge.recipes.data.mock.CATALOG_ASSET_PATH
import com.joaquim.recimechallenge.recipes.data.toRecipe
import java.io.File

const val DATASET_ASSETS_DIR = "src/main/assets"
const val ASSET_URL_PREFIX = "file:///android_asset/"
const val DATASET_COMMON_INGREDIENT = "garlic"
const val DATASET_PAIRED_INGREDIENT = "lemon"
const val DATASET_INSTRUCTION_ONLY_WORD = "overnight"

val datasetNutIngredients = listOf("peanut", "walnut")
val datasetAccentedWords = listOf("Jalapeño", "Crème Fraîche")
val datasetRequiredServings = listOf(1, 2, 4, 6, 8)
val datasetIdFormat = Regex("r\\d{2}")

internal val datasetDtos = AppJson.decodeFromString<RecipesResponseDto>(File(DATASET_ASSETS_DIR, CATALOG_ASSET_PATH).readText()).recipes
val datasetRecipes = datasetDtos.map { it.toRecipe() }

package com.joaquim.recimechallenge.testdata

const val DATASET_ASSETS_DIR = "src/main/assets"
const val ASSET_URL_PREFIX = "file:///android_asset/"
const val DATASET_COMMON_INGREDIENT = "garlic"
const val DATASET_PAIRED_INGREDIENT = "lemon"
const val DATASET_INSTRUCTION_ONLY_WORD = "overnight"

val datasetNutIngredients = listOf("peanut", "walnut")
val datasetAccentedWords = listOf("Jalapeño", "Crème Fraîche")
val datasetRequiredServings = listOf(1, 2, 4, 6, 8)
val datasetIdFormat = Regex("r\\d{2}")

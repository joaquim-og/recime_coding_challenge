package com.joaquim.recimechallenge.saved.data

import com.joaquim.recimechallenge.core.data.AppJson
import com.joaquim.recimechallenge.recipes.domain.Recipe
import kotlinx.serialization.SerializationException

fun Recipe.toSavedRecipeEntity(savedAtMillis: Long): SavedRecipeEntity = SavedRecipeEntity(
    id = id,
    savedAtMillis = savedAtMillis,
    recipeJson = AppJson.encodeToString(this),
)

fun SavedRecipeEntity.toRecipeOrNull(): Recipe? = try {
    AppJson.decodeFromString<Recipe>(recipeJson)
} catch (e: SerializationException) {
    null
}

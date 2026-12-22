package com.joaquim.recimechallenge.recipes.domain

import kotlinx.serialization.Serializable

@Serializable
data class RecipeQuery(
    val text: String = "",
    val vegetarian: Boolean? = null,
    val minServings: Int? = null,
    val includeIngredients: List<String> = emptyList(),
    val excludeIngredients: List<String> = emptyList(),
)

internal fun List<String>.normalizedTerms(): List<String> = map { it.trim() }
    .filter { it.isNotEmpty() }
    .distinctBy { it.lowercase() }

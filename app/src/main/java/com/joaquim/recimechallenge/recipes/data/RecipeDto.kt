package com.joaquim.recimechallenge.recipes.data

import kotlinx.serialization.Serializable

@Serializable
data class RecipesResponseDto(
    val recipes: List<RecipeDto>,
)

@Serializable
data class RecipeDto(
    val id: String,
    val title: String,
    val description: String,
    val servings: Int,
    val imageUrl: String? = null,
    val dietaryAttributes: List<String> = emptyList(),
    val ingredients: List<IngredientDto>,
    val instructions: List<String>,
)

@Serializable
data class IngredientDto(
    val name: String,
    val quantity: String,
)

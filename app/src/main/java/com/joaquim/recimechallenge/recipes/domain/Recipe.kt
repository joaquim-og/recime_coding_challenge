package com.joaquim.recimechallenge.recipes.domain

import kotlinx.serialization.Serializable

@Serializable
data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val servings: Int,
    val ingredients: List<Ingredient>,
    val instructions: List<String>,
    val dietaryAttributes: Set<DietaryAttribute>,
)

@Serializable
data class Ingredient(
    val name: String,
    val quantity: String,
)

@Serializable
enum class DietaryAttribute {
    VEGETARIAN,
    VEGAN,
    GLUTEN_FREE,
    DAIRY_FREE,
}

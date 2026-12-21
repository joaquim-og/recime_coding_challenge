package com.joaquim.recimechallenge.recipes.domain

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

data class Ingredient(
    val name: String,
    val quantity: String,
)

enum class DietaryAttribute {
    VEGETARIAN,
    VEGAN,
    GLUTEN_FREE,
    DAIRY_FREE,
}

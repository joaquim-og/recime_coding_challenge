package com.joaquim.recimechallenge.recipes.data

import com.joaquim.recimechallenge.recipes.domain.DietaryAttribute
import com.joaquim.recimechallenge.recipes.domain.Ingredient
import com.joaquim.recimechallenge.recipes.domain.Recipe

private const val VEGETARIAN_WIRE_NAME = "vegetarian"
private const val VEGAN_WIRE_NAME = "vegan"
private const val GLUTEN_FREE_WIRE_NAME = "gluten-free"
private const val DAIRY_FREE_WIRE_NAME = "dairy-free"

private val dietaryWireNames =
    mapOf(
        DietaryAttribute.VEGETARIAN to VEGETARIAN_WIRE_NAME,
        DietaryAttribute.VEGAN to VEGAN_WIRE_NAME,
        DietaryAttribute.GLUTEN_FREE to GLUTEN_FREE_WIRE_NAME,
        DietaryAttribute.DAIRY_FREE to DAIRY_FREE_WIRE_NAME,
    )

fun RecipeDto.toRecipe(): Recipe = Recipe(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl?.takeIf { it.isNotBlank() },
    servings = servings,
    ingredients = ingredients.map { Ingredient(name = it.name, quantity = it.quantity) },
    instructions = instructions,
    dietaryAttributes = dietaryAttributes.mapNotNull { it.toDietaryAttributeOrNull() }.toSet(),
)

fun Recipe.toRecipeDto(): RecipeDto = RecipeDto(
    id = id,
    title = title,
    description = description,
    servings = servings,
    imageUrl = imageUrl,
    dietaryAttributes = dietaryAttributes.map { dietaryWireNames.getValue(it) },
    ingredients = ingredients.map { IngredientDto(name = it.name, quantity = it.quantity) },
    instructions = instructions,
)

private fun String.toDietaryAttributeOrNull(): DietaryAttribute? = dietaryWireNames.entries.firstOrNull { it.value == this }?.key

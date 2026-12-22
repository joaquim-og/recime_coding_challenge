package com.joaquim.recimechallenge.recipes.presentation.preview

import com.joaquim.recimechallenge.recipes.domain.DietaryAttribute
import com.joaquim.recimechallenge.recipes.domain.Ingredient
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.presentation.model.toRecipeCardUi

internal val sampleRecipes = listOf(
    Recipe(
        id = "s01",
        title = "Lemon garlic chicken",
        description = "Crisp-skinned thighs roasted over lemon slices and whole garlic cloves.",
        imageUrl = null,
        servings = 4,
        ingredients = listOf(
            Ingredient(name = "chicken thighs", quantity = "8"),
            Ingredient(name = "garlic", quantity = "6 cloves"),
            Ingredient(name = "lemon", quantity = "1"),
        ),
        instructions = listOf("Season the chicken.", "Roast until golden."),
        dietaryAttributes = setOf(DietaryAttribute.GLUTEN_FREE, DietaryAttribute.DAIRY_FREE),
    ),
    Recipe(
        id = "s02",
        title = "Slow-roasted tomato and white bean stew with crusty bread",
        description = "A one-pot dinner that tastes better the next day, finished with basil and good olive oil.",
        imageUrl = null,
        servings = 6,
        ingredients = listOf(
            Ingredient(name = "cherry tomatoes", quantity = "600 g"),
            Ingredient(name = "white beans", quantity = "2 tins"),
        ),
        instructions = listOf("Roast the tomatoes.", "Simmer with the beans."),
        dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN, DietaryAttribute.VEGAN, DietaryAttribute.DAIRY_FREE),
    ),
    Recipe(
        id = "s03",
        title = "Beef ragù",
        description = "Rich and slow.",
        imageUrl = null,
        servings = 8,
        ingredients = listOf(
            Ingredient(name = "beef chuck", quantity = "1 kg"),
            Ingredient(name = "red wine", quantity = "250 ml"),
        ),
        instructions = listOf("Brown the beef.", "Braise for three hours."),
        dietaryAttributes = emptySet(),
    ),
)

internal val sampleRecipeCards = sampleRecipes.map { it.toRecipeCardUi() }

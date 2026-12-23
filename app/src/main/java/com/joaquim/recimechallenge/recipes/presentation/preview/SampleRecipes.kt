package com.joaquim.recimechallenge.recipes.presentation.preview

import com.joaquim.recimechallenge.recipes.domain.DietaryAttribute
import com.joaquim.recimechallenge.recipes.domain.Ingredient
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.presentation.model.toRecipeCardUi
import com.joaquim.recimechallenge.recipes.presentation.model.toRecipeDetailUi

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
            Ingredient(name = "garlic", quantity = "4 cloves"),
            Ingredient(name = "lemon", quantity = "1"),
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

internal val sampleRecipeDetail = sampleRecipes.first().toRecipeDetailUi()

internal val sampleLongRecipeDetail = Recipe(
    id = "s04",
    title = "Weekend vegetable paella with saffron, artichokes and smoked paprika",
    description = "A wide pan of saffron rice with seasonal vegetables, built in layers and left alone until the base turns crisp.",
    imageUrl = null,
    servings = 6,
    ingredients = listOf(
        Ingredient(name = "paella rice", quantity = "400 g"),
        Ingredient(name = "vegetable stock", quantity = "1 l"),
        Ingredient(name = "saffron", quantity = "1 pinch"),
        Ingredient(name = "olive oil", quantity = "4 tbsp"),
        Ingredient(name = "onion", quantity = "1"),
        Ingredient(name = "garlic", quantity = "4 cloves"),
        Ingredient(name = "red pepper", quantity = "1"),
        Ingredient(name = "green beans", quantity = "200 g"),
        Ingredient(name = "artichoke hearts", quantity = "1 jar"),
        Ingredient(name = "chopped tomatoes", quantity = "200 g"),
        Ingredient(name = "smoked paprika", quantity = "2 tsp"),
        Ingredient(name = "lemon", quantity = "1"),
        Ingredient(name = "flat-leaf parsley", quantity = "1 handful"),
    ),
    instructions = listOf(
        "Warm the stock and steep the saffron in it.",
        "Soften the onion and pepper in the olive oil over a medium heat.",
        "Add the garlic, paprika and tomatoes and cook until jammy.",
        "Stir in the rice so every grain is coated.",
        "Pour in the stock, spread the rice evenly and stop stirring.",
        "Arrange the green beans and artichokes on top.",
        "Simmer until the stock is absorbed and the base starts to crackle.",
        "Rest under a clean towel, then finish with lemon and parsley.",
    ),
    dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN, DietaryAttribute.VEGAN, DietaryAttribute.GLUTEN_FREE, DietaryAttribute.DAIRY_FREE),
).toRecipeDetailUi()

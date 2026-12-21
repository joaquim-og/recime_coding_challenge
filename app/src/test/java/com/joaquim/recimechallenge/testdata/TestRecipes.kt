package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.recipes.domain.DietaryAttribute
import com.joaquim.recimechallenge.recipes.domain.Ingredient
import com.joaquim.recimechallenge.recipes.domain.Recipe

val wholeChicken = Ingredient(name = "whole chicken", quantity = "1")
val garlicCloves = Ingredient(name = "garlic cloves", quantity = "6")
val lemon = Ingredient(name = "lemon", quantity = "1")
val garlic = Ingredient(name = "Garlic", quantity = "2 cloves")
val carrots = Ingredient(name = "carrots", quantity = "2")
val peanuts = Ingredient(name = "peanuts", quantity = "1 tbsp")

val shakshuka =
    Recipe(
        id = "r01",
        title = "Shakshuka",
        description = "Eggs in tomato sauce",
        imageUrl = null,
        servings = 2,
        ingredients = listOf(Ingredient(name = "eggs", quantity = "4"), Ingredient(name = "chopped tomatoes", quantity = "400 g")),
        instructions = listOf("Simmer the sauce.", "Poach the eggs."),
        dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN, DietaryAttribute.GLUTEN_FREE),
    )

val roastChicken =
    Recipe(
        id = "r02",
        title = "Garlic Lemon Roast Chicken",
        description = "Sunday roast",
        imageUrl = ASSET_URL_PREFIX + "images/r02.jpg",
        servings = 4,
        ingredients = listOf(wholeChicken, garlicCloves, lemon),
        instructions = listOf("Roast until golden."),
        dietaryAttributes = setOf(DietaryAttribute.GLUTEN_FREE, DietaryAttribute.DAIRY_FREE),
    )

val lentilSoup =
    Recipe(
        id = "r03",
        title = "Lentil Soup",
        description = "A warming bowl",
        imageUrl = null,
        servings = 2,
        ingredients = listOf(Ingredient(name = "red lentils", quantity = "200 g"), garlic, carrots),
        instructions = listOf("Simmer gently.", "Blend half."),
        dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN, DietaryAttribute.VEGAN),
    )

val muesli =
    Recipe(
        id = "r04",
        title = "Bircher Muesli",
        description = "Creamy oats & Jalapeño jam",
        imageUrl = null,
        servings = 1,
        ingredients = listOf(Ingredient(name = "rolled oats", quantity = "50 g"), peanuts),
        instructions = listOf("Leave in the fridge overnight."),
        dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN),
    )

val testRecipes = listOf(shakshuka, roastChicken, lentilSoup, muesli)

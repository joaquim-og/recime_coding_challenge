package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery

data class RecipeQueryCase(
    val name: String,
    val query: RecipeQuery,
    val expected: List<Recipe>,
)

val recipeQueryCases =
    listOf(
        RecipeQueryCase("empty query returns everything in order", RecipeQuery(), testRecipes),
        RecipeQueryCase("blank text is no constraint", RecipeQuery(text = BLANK), testRecipes),
        RecipeQueryCase("text matches the title", RecipeQuery(text = roastChicken.title), listOf(roastChicken)),
        RecipeQueryCase("text matches the description", RecipeQuery(text = lentilSoup.description), listOf(lentilSoup)),
        RecipeQueryCase("text matches only an instruction step", RecipeQuery(text = muesli.instructions.first()), listOf(muesli)),
        RecipeQueryCase("text is trimmed and case-insensitive", RecipeQuery(text = muesli.description.uppercase().padded()), listOf(muesli)),
        RecipeQueryCase("text does not search ingredient names", RecipeQuery(text = carrots.name), emptyList()),
        RecipeQueryCase("vegetarian only", RecipeQuery(vegetarian = true), listOf(shakshuka, lentilSoup, muesli)),
        RecipeQueryCase("non-vegetarian only", RecipeQuery(vegetarian = false), listOf(roastChicken)),
        RecipeQueryCase("servings boundary: N includes a recipe serving N", RecipeQuery(minServings = lentilSoup.servings), listOf(shakshuka, roastChicken, lentilSoup)),
        RecipeQueryCase("servings boundary: N+1 excludes a recipe serving N", RecipeQuery(minServings = lentilSoup.servings + 1), listOf(roastChicken)),
        RecipeQueryCase(
            "include is a case-insensitive substring",
            RecipeQuery(includeIngredients = listOf(garlic.name.uppercase())),
            listOf(roastChicken, lentilSoup),
        ),
        RecipeQueryCase("include needs every term", RecipeQuery(includeIngredients = listOf(garlic.name, lemon.name)), listOf(roastChicken)),
        RecipeQueryCase(
            "include terms are trimmed and blanks dropped",
            RecipeQuery(includeIngredients = listOf(lemon.name.padded(), BLANK)),
            listOf(roastChicken),
        ),
        RecipeQueryCase(
            "exclude removes any match, as a case-insensitive substring",
            RecipeQuery(excludeIngredients = listOf(peanuts.name.uppercase(), garlic.name)),
            listOf(shakshuka),
        ),
        RecipeQueryCase(
            "same term in include and exclude gives nothing",
            RecipeQuery(includeIngredients = listOf(garlic.name), excludeIngredients = listOf(garlic.name)),
            emptyList(),
        ),
        RecipeQueryCase(
            "filters combine with AND",
            RecipeQuery(
                text = lentilSoup.title,
                vegetarian = true,
                minServings = lentilSoup.servings,
                includeIngredients = listOf(garlic.name),
                excludeIngredients = listOf(peanuts.name),
            ),
            listOf(lentilSoup),
        ),
        RecipeQueryCase(
            "one failing filter rejects the recipe",
            RecipeQuery(vegetarian = true, minServings = lentilSoup.servings, includeIngredients = listOf(lemon.name)),
            emptyList(),
        ),
    )

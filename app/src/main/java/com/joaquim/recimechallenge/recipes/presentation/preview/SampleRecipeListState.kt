package com.joaquim.recimechallenge.recipes.presentation.preview

import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.domain.matches
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListState
import com.joaquim.recimechallenge.recipes.presentation.list.withFilters
import com.joaquim.recimechallenge.recipes.presentation.list.withResults

internal const val SAMPLE_SEARCH_TEXT = "stew"

internal val sampleFilters = RecipeQuery(
    vegetarian = true,
    minServings = 4,
    includeIngredients = listOf("garlic", "lemon"),
    excludeIngredients = listOf("peanuts"),
)

internal val sampleFilteredState = RecipeListState(searchText = SAMPLE_SEARCH_TEXT)
    .withFilters(sampleFilters)
    .withResults(sampleRecipes.filter { it.matches(sampleFilters.copy(text = SAMPLE_SEARCH_TEXT)) }, sampleFilters)

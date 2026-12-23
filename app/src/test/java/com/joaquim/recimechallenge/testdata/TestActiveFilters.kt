package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.recipes.presentation.list.ActiveFilterUi
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListAction

val vegetarianChip = ActiveFilterUi(
    label = UiText.StringResource(R.string.dietary_vegetarian),
    onRemove = RecipeListAction.OnVegetarianChange(false),
)

fun servesChip(servings: Int) = ActiveFilterUi(
    label = UiText.StringResource(R.string.filter_serves_at_least, listOf(servings)),
    onRemove = RecipeListAction.OnMinServingsChange(null),
)

fun withChip(term: String) = ActiveFilterUi(
    label = UiText.StringResource(R.string.filter_with, listOf(term)),
    onRemove = RecipeListAction.OnRemoveInclude(term),
)

fun withoutChip(term: String) = ActiveFilterUi(
    label = UiText.StringResource(R.string.filter_without, listOf(term)),
    onRemove = RecipeListAction.OnRemoveExclude(term),
)

fun recipeCountSummary(count: Int): UiText = UiText.PluralResource(R.plurals.recipes_count, count, listOf(count))

val filtersLabelUi: UiText = UiText.StringResource(R.string.filters_title)

fun filtersLabelUi(count: Int): UiText = UiText.StringResource(R.string.filters_title_with_count, listOf(count))

val showRecipesLabelUi: UiText = UiText.StringResource(R.string.filters_show_recipes)

val noMatchingRecipesLabelUi: UiText = UiText.StringResource(R.string.filters_no_results)

fun showResultsLabelUi(count: Int): UiText = UiText.PluralResource(R.plurals.filters_show_results, count, listOf(count))

val savedChip = ActiveFilterUi(
    label = UiText.StringResource(R.string.recipe_saved),
    onRemove = RecipeListAction.OnSavedOnlyChange(false),
)

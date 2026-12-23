package com.joaquim.recimechallenge.recipes.presentation.list

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.presentation.MessageUi
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.domain.matches
import com.joaquim.recimechallenge.recipes.presentation.model.RecipeCardUi
import com.joaquim.recimechallenge.recipes.presentation.model.toRecipeCardUi

data class RecipeListState(
    val searchText: String = "",
    val filters: RecipeQuery = RecipeQuery(),
    val savedOnly: Boolean = false,
    val includeDraft: String = "",
    val excludeDraft: String = "",
    val recipes: List<RecipeCardUi> = emptyList(),
    val resultSummary: UiText? = null,
    val activeFilters: List<ActiveFilterUi> = emptyList(),
    val filtersLabel: UiText = UiText.StringResource(R.string.filters_title),
    val showResultsLabel: UiText = showRecipesLabel,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val message: MessageUi<RecipeListAction>? = null,
    val isFilterSheetOpen: Boolean = false,
    val selectedRecipeId: String? = null,
)

internal val showRecipesLabel: UiText = UiText.StringResource(R.string.filters_show_recipes)

internal fun RecipeListState.withFilters(
    filters: RecipeQuery,
    savedOnly: Boolean = this.savedOnly,
): RecipeListState {
    val activeFilters = if (savedOnly) listOf(savedFilter) + filters.toActiveFilters() else filters.toActiveFilters()
    return copy(
        filters = filters,
        savedOnly = savedOnly,
        activeFilters = activeFilters,
        filtersLabel = if (activeFilters.isEmpty()) {
            UiText.StringResource(R.string.filters_title)
        } else {
            UiText.StringResource(R.string.filters_title_with_count, listOf(activeFilters.size))
        },
    )
}

internal fun RecipeListState.withResults(
    recipes: List<Recipe>,
    query: RecipeQuery,
): RecipeListState = copy(
    recipes = recipes.map { it.toRecipeCardUi(isSelected = it.id == selectedRecipeId) },
    resultSummary = if (recipes.isEmpty()) null else UiText.PluralResource(R.plurals.recipes_count, recipes.size, listOf(recipes.size)),
    showResultsLabel = if (recipes.isEmpty()) {
        UiText.StringResource(R.string.filters_no_results)
    } else {
        UiText.PluralResource(R.plurals.filters_show_results, recipes.size, listOf(recipes.size))
    },
    isLoading = false,
    isRefreshing = false,
    message = when {
        recipes.isNotEmpty() -> null
        query == RecipeQuery() -> emptyCatalogMessage
        else -> noResultsMessage
    },
)

internal fun RecipeListState.withSavedResults(
    saved: List<Recipe>,
    query: RecipeQuery,
): RecipeListState {
    val results = withResults(saved.filter { it.matches(query) }, query)
    return if (saved.isEmpty()) results.copy(message = noSavedRecipesMessage) else results
}

internal fun RecipeListState.withSavedIds(savedIds: Set<String>): RecipeListState = copy(
    recipes = recipes.map { it.copy(isSaved = it.id in savedIds) },
)

internal fun RecipeListState.withSelection(recipeId: String?): RecipeListState = copy(
    recipes = recipes.map { it.copy(isSelected = it.id == recipeId) },
    selectedRecipeId = recipeId,
)

private val savedFilter = ActiveFilterUi(UiText.StringResource(R.string.recipe_saved), RecipeListAction.OnSavedOnlyChange(false))

private fun RecipeQuery.toActiveFilters(): List<ActiveFilterUi> = buildList {
    if (vegetarian == true) {
        add(ActiveFilterUi(UiText.StringResource(R.string.dietary_vegetarian), RecipeListAction.OnVegetarianChange(false)))
    }
    minServings?.let {
        add(ActiveFilterUi(UiText.StringResource(R.string.filter_serves_at_least, listOf(it)), RecipeListAction.OnMinServingsChange(null)))
    }
    includeIngredients.forEach {
        add(ActiveFilterUi(UiText.StringResource(R.string.filter_with, listOf(it)), RecipeListAction.OnRemoveInclude(it)))
    }
    excludeIngredients.forEach {
        add(ActiveFilterUi(UiText.StringResource(R.string.filter_without, listOf(it)), RecipeListAction.OnRemoveExclude(it)))
    }
}

package com.joaquim.recimechallenge.recipes.presentation.list

sealed interface RecipeListAction {
    data class OnSearchTextChange(val text: String) : RecipeListAction

    data object OnClearSearch : RecipeListAction

    data object OnOpenFilters : RecipeListAction

    data object OnDismissFilters : RecipeListAction

    data class OnVegetarianChange(val enabled: Boolean) : RecipeListAction

    data class OnMinServingsChange(val servings: Int?) : RecipeListAction

    data class OnIncludeDraftChange(val text: String) : RecipeListAction

    data object OnAddInclude : RecipeListAction

    data class OnRemoveInclude(val term: String) : RecipeListAction

    data class OnExcludeDraftChange(val text: String) : RecipeListAction

    data object OnAddExclude : RecipeListAction

    data class OnRemoveExclude(val term: String) : RecipeListAction

    data class OnSavedOnlyChange(val enabled: Boolean) : RecipeListAction

    data object OnClearFilters : RecipeListAction

    data object OnClearAll : RecipeListAction

    data object OnRetry : RecipeListAction

    data class OnRecipeClick(val id: String) : RecipeListAction

    data class OnSelectionChange(val id: String?) : RecipeListAction
}

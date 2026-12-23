package com.joaquim.recimechallenge.testutil

import androidx.lifecycle.SavedStateHandle
import com.joaquim.recimechallenge.recipes.domain.RecipeRepository
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListAction
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListViewModel
import com.joaquim.recimechallenge.saved.FakeSavedRecipeRepository
import com.joaquim.recimechallenge.saved.domain.SavedRecipeRepository
import com.joaquim.recimechallenge.testdata.garlic
import com.joaquim.recimechallenge.testdata.peanuts
import com.joaquim.recimechallenge.testdata.roastChicken
import kotlinx.coroutines.test.TestScope

fun TestScope.loadedRecipeListViewModel(
    repository: RecipeRepository,
    savedStateHandle: SavedStateHandle = SavedStateHandle(),
    savedRepository: SavedRecipeRepository = FakeSavedRecipeRepository(),
): RecipeListViewModel = RecipeListViewModel(repository, savedRepository, savedStateHandle).also { collectUntilIdle(it.state) }

fun RecipeListViewModel.applyEveryFilter() {
    onAction(RecipeListAction.OnVegetarianChange(true))
    onAction(RecipeListAction.OnMinServingsChange(roastChicken.servings))
    onAction(RecipeListAction.OnIncludeDraftChange(garlic.name))
    onAction(RecipeListAction.OnAddInclude)
    onAction(RecipeListAction.OnExcludeDraftChange(peanuts.name))
    onAction(RecipeListAction.OnAddExclude)
}

package com.joaquim.recimechallenge.recipes.presentation.browser

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.joaquim.recimechallenge.core.designsystem.components.MessageState
import com.joaquim.recimechallenge.core.designsystem.preview.ScreenPreviews
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.presentation.detail.RecipeDetailRoot
import com.joaquim.recimechallenge.recipes.presentation.detail.RecipeDetailScreen
import com.joaquim.recimechallenge.recipes.presentation.detail.RecipeDetailState
import com.joaquim.recimechallenge.recipes.presentation.detail.selectRecipeMessage
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListRoot
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListScreen
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListState
import com.joaquim.recimechallenge.recipes.presentation.list.withResults
import com.joaquim.recimechallenge.recipes.presentation.list.withSelection
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleRecipeDetail
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleRecipes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun RecipeBrowser() {
    val navigator = rememberListDetailPaneScaffoldNavigator<String>()
    val scope = rememberCoroutineScope()
    val selectedRecipeId = navigator.currentDestination?.contentKey
    val isSinglePane = PaneAdaptedValue.Hidden in listOf(
        navigator.scaffoldValue[ListDetailPaneScaffoldRole.List],
        navigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail],
    )
    var lastOpenedRecipeId by remember { mutableStateOf(selectedRecipeId) }
    val detailRecipeId = selectedRecipeId ?: lastOpenedRecipeId.takeIf { isSinglePane }
    SideEffect {
        if (selectedRecipeId != null) lastOpenedRecipeId = selectedRecipeId
    }
    RecipeBrowserLayout(
        navigator = navigator,
        listPane = {
            RecipeListRoot(
                selectedRecipeId = selectedRecipeId.takeUnless { isSinglePane },
                onOpenRecipe = { id -> scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id) } },
            )
        },
        detailPane = {
            if (detailRecipeId == null) {
                RecipeDetailPlaceholder()
            } else {
                key(detailRecipeId) {
                    RecipeDetailRoot(
                        recipeId = detailRecipeId,
                        showBack = isSinglePane,
                        onBack = { scope.launch { navigator.navigateBack() } },
                    )
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun RecipeBrowserLayout(
    navigator: ThreePaneScaffoldNavigator<String>,
    listPane: @Composable () -> Unit,
    detailPane: @Composable () -> Unit,
) {
    NavigableListDetailPaneScaffold(
        navigator = navigator,
        listPane = { AnimatedPane { listPane() } },
        detailPane = { AnimatedPane { detailPane() } },
    )
}

@Composable
private fun RecipeDetailPlaceholder() {
    Scaffold { innerPadding ->
        MessageState(
            message = selectRecipeMessage,
            onAction = {},
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@ScreenPreviews
@Composable
internal fun RecipeBrowserLayoutPreview() {
    val selectedRecipe = sampleRecipes.first()
    RecipeBrowserLayout(
        navigator = rememberListDetailPaneScaffoldNavigator<String>(),
        listPane = {
            RecipeListScreen(
                state = RecipeListState()
                    .withResults(sampleRecipes, RecipeQuery())
                    .withSelection(selectedRecipe.id),
                onAction = {},
            )
        },
        detailPane = {
            RecipeDetailScreen(
                state = RecipeDetailState(recipe = sampleRecipeDetail, isLoading = false),
                showBack = false,
                onAction = {},
            )
        },
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@ScreenPreviews
@Composable
internal fun RecipeBrowserLayoutNothingSelectedPreview() {
    RecipeBrowserLayout(
        navigator = rememberListDetailPaneScaffoldNavigator<String>(),
        listPane = {
            RecipeListScreen(
                state = RecipeListState().withResults(sampleRecipes, RecipeQuery()),
                onAction = {},
            )
        },
        detailPane = { RecipeDetailPlaceholder() },
    )
}

package com.joaquim.recimechallenge.recipes.presentation.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.components.ContentCrossfade
import com.joaquim.recimechallenge.core.designsystem.components.LoadingState
import com.joaquim.recimechallenge.core.designsystem.components.MessageState
import com.joaquim.recimechallenge.core.designsystem.components.SearchField
import com.joaquim.recimechallenge.core.designsystem.preview.ScreenPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_MEDIUM_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_SHORT_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingMedium
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingSmall
import com.joaquim.recimechallenge.core.designsystem.theme.standardTween
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.presentation.ObserveAsEvents
import com.joaquim.recimechallenge.core.presentation.asString
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.presentation.components.ActiveFilterChips
import com.joaquim.recimechallenge.recipes.presentation.components.FilterSheet
import com.joaquim.recimechallenge.recipes.presentation.components.RecipeCard
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleFilteredState
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleFilters
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleRecipes
import org.koin.androidx.compose.koinViewModel

private val CardMinWidth = 280.dp

@Composable
fun RecipeListRoot(
    selectedRecipeId: String?,
    onOpenRecipe: (String) -> Unit,
    viewModel: RecipeListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is RecipeListEvent.OpenRecipe -> onOpenRecipe(event.id)
        }
    }
    LaunchedEffect(selectedRecipeId) {
        viewModel.onAction(RecipeListAction.OnSelectionChange(selectedRecipeId))
    }
    RecipeListScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun RecipeListScreen(
    state: RecipeListState,
    onAction: (RecipeListAction) -> Unit,
) {
    val gridState = rememberLazyGridState()
    val recipeIds = state.recipes.map { it.id }
    var shownRecipeIds by rememberSaveable { mutableStateOf(recipeIds) }
    if (!state.isLoading && recipeIds != shownRecipeIds) {
        SideEffect {
            gridState.requestScrollToItem(0)
            shownRecipeIds = recipeIds
        }
    }
    Scaffold(
        modifier = Modifier.focusTarget(),
        topBar = {
            RecipeListTopBar(
                state = state,
                onAction = onAction,
            )
        },
    ) { innerPadding ->
        Box {
            ContentCrossfade(
                targetState = state,
                contentKey = { it.isLoading to it.message },
            ) { shown ->
                when {
                    shown.isLoading -> LoadingState(
                        label = stringResource(R.string.recipes_loading),
                        modifier = Modifier.padding(innerPadding),
                    )

                    shown.message != null -> MessageState(
                        message = shown.message,
                        onAction = onAction,
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding),
                    )

                    else -> LazyVerticalGrid(
                        columns = GridCells.Adaptive(CardMinWidth),
                        state = gridState,
                        contentPadding = innerPadding + PaddingValues(SpacingMedium),
                        verticalArrangement = Arrangement.spacedBy(SpacingMedium),
                        horizontalArrangement = Arrangement.spacedBy(SpacingMedium),
                    ) {
                        items(items = shown.recipes, key = { it.id }) { recipe ->
                            RecipeCard(
                                recipe = recipe,
                                onClickLabel = stringResource(R.string.recipe_open),
                                onClick = { onAction(RecipeListAction.OnRecipeClick(recipe.id)) },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = standardTween(MOTION_DURATION_SHORT_MILLIS),
                                    placementSpec = standardTween(MOTION_DURATION_MEDIUM_MILLIS),
                                    fadeOutSpec = standardTween(MOTION_DURATION_SHORT_MILLIS),
                                ),
                            )
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = state.isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = innerPadding.calculateTopPadding()),
                enter = fadeIn(standardTween(MOTION_DURATION_SHORT_MILLIS)),
                exit = fadeOut(standardTween(MOTION_DURATION_SHORT_MILLIS)),
            ) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
    if (state.isFilterSheetOpen) {
        FilterSheet(
            filters = state.filters,
            savedOnly = state.savedOnly,
            includeDraft = state.includeDraft,
            excludeDraft = state.excludeDraft,
            showResultsLabel = state.showResultsLabel.asString(),
            onAction = onAction,
        )
    }
}

@Composable
private fun RecipeListTopBar(
    state: RecipeListState,
    onAction: (RecipeListAction) -> Unit,
) {
    Surface {
        Column(modifier = Modifier.windowInsetsPadding(TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Horizontal))) {
            TopAppBar(title = { Text(text = stringResource(R.string.app_name)) })
            SearchField(
                text = state.searchText,
                placeholder = stringResource(R.string.search_placeholder),
                clearLabel = stringResource(R.string.search_clear),
                onTextChange = { onAction(RecipeListAction.OnSearchTextChange(it)) },
                onClear = { onAction(RecipeListAction.OnClearSearch) },
                modifier = Modifier.padding(horizontal = SpacingMedium),
            )
            ActiveFilterChips(
                filtersLabel = state.filtersLabel.asString(),
                filters = state.activeFilters,
                onAction = onAction,
                modifier = Modifier.padding(top = SpacingSmall),
            )
            ContentCrossfade(
                targetState = state.resultSummary,
                contentKey = { it },
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            ) { summary ->
                if (summary != null) {
                    Text(
                        text = summary.asString(),
                        modifier = Modifier.padding(start = SpacingMedium, end = SpacingMedium, bottom = SpacingSmall),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@ScreenPreviews
@Composable
internal fun RecipeListScreenResultsPreview() {
    RecipeListScreen(
        state = RecipeListState().withResults(sampleRecipes, RecipeQuery()),
        onAction = {},
    )
}

@ScreenPreviews
@Composable
internal fun RecipeListScreenFiltersActivePreview() {
    RecipeListScreen(
        state = sampleFilteredState,
        onAction = {},
    )
}

@ScreenPreviews
@Composable
private fun RecipeListScreenRefreshingPreview() {
    RecipeListScreen(
        state = sampleFilteredState.copy(isRefreshing = true),
        onAction = {},
    )
}

@ScreenPreviews
@Composable
private fun RecipeListScreenLoadingPreview() {
    RecipeListScreen(
        state = RecipeListState(),
        onAction = {},
    )
}

@ScreenPreviews
@Composable
private fun RecipeListScreenEmptyPreview() {
    RecipeListScreen(
        state = RecipeListState().withResults(emptyList(), RecipeQuery()),
        onAction = {},
    )
}

@ScreenPreviews
@Composable
internal fun RecipeListScreenNoResultsPreview() {
    RecipeListScreen(
        state = sampleFilteredState.withResults(emptyList(), sampleFilters),
        onAction = {},
    )
}

@ScreenPreviews
@Composable
private fun RecipeListScreenNoSavedRecipesPreview() {
    RecipeListScreen(
        state = RecipeListState()
            .withFilters(RecipeQuery(), savedOnly = true)
            .withSavedResults(emptyList(), RecipeQuery()),
        onAction = {},
    )
}

@ScreenPreviews
@Composable
private fun RecipeListScreenErrorPreview() {
    RecipeListScreen(
        state = RecipeListState(isLoading = false, message = DataError.Network.SERVER_ERROR.toRecipeListMessage()),
        onAction = {},
    )
}

@ScreenPreviews
@Composable
internal fun RecipeListScreenNoConnectionPreview() {
    RecipeListScreen(
        state = RecipeListState(isLoading = false, message = DataError.Network.NO_CONNECTION.toRecipeListMessage()),
        onAction = {},
    )
}

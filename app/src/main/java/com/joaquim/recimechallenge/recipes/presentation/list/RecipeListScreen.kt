package com.joaquim.recimechallenge.recipes.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.components.ContentCrossfade
import com.joaquim.recimechallenge.core.designsystem.components.LoadingState
import com.joaquim.recimechallenge.core.designsystem.components.MessageState
import com.joaquim.recimechallenge.core.designsystem.preview.ScreenPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_MEDIUM_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_SHORT_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingMedium
import com.joaquim.recimechallenge.core.designsystem.theme.standardTween
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.recipes.presentation.components.RecipeCard
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleRecipeCards
import org.koin.androidx.compose.koinViewModel

private val CardMinWidth = 280.dp

@Composable
fun RecipeListRoot(viewModel: RecipeListViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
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
    Scaffold(
        topBar = { TopAppBar(title = { Text(text = stringResource(R.string.app_name)) }) },
    ) { innerPadding ->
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
                    modifier = Modifier.padding(innerPadding),
                )

                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(CardMinWidth),
                    contentPadding = innerPadding + PaddingValues(SpacingMedium),
                    verticalArrangement = Arrangement.spacedBy(SpacingMedium),
                    horizontalArrangement = Arrangement.spacedBy(SpacingMedium),
                ) {
                    items(items = shown.recipes, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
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
    }
}

@ScreenPreviews
@Composable
private fun RecipeListScreenResultsPreview() {
    RecipeListScreen(
        state = RecipeListState(recipes = sampleRecipeCards, isLoading = false),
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
        state = RecipeListState(isLoading = false, message = emptyCatalogMessage),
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
private fun RecipeListScreenNoConnectionPreview() {
    RecipeListScreen(
        state = RecipeListState(isLoading = false, message = DataError.Network.NO_CONNECTION.toRecipeListMessage()),
        onAction = {},
    )
}

package com.joaquim.recimechallenge.recipes.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.components.ContentCrossfade
import com.joaquim.recimechallenge.core.designsystem.components.LoadingState
import com.joaquim.recimechallenge.core.designsystem.components.MessageState
import com.joaquim.recimechallenge.core.designsystem.components.SectionHeading
import com.joaquim.recimechallenge.core.designsystem.preview.ScreenPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.DetailMaxWidth
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingLarge
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingMedium
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingSmall
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.presentation.ObserveAsEvents
import com.joaquim.recimechallenge.core.presentation.asString
import com.joaquim.recimechallenge.recipes.presentation.components.IngredientRow
import com.joaquim.recimechallenge.recipes.presentation.components.RecipeFacts
import com.joaquim.recimechallenge.recipes.presentation.components.RecipeImage
import com.joaquim.recimechallenge.recipes.presentation.components.RecipeStepRow
import com.joaquim.recimechallenge.recipes.presentation.components.SaveToggleButton
import com.joaquim.recimechallenge.recipes.presentation.model.RecipeDetailUi
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleLongRecipeDetail
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleRecipeDetail
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private const val HEADER_IMAGE_ASPECT_RATIO = 16f / 9f
private val HeaderImageMaxHeight = 280.dp

@Composable
fun RecipeDetailRoot(
    recipeId: String,
    showBack: Boolean,
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel = koinViewModel(key = recipeId) { parametersOf(recipeId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            RecipeDetailEvent.NavigateBack -> onBack()
            is RecipeDetailEvent.ShowMessage -> scope.launch { snackbarHostState.showSnackbar(event.message.asString(resources)) }
        }
    }
    RecipeDetailScreen(
        state = state,
        showBack = showBack,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun RecipeDetailScreen(
    state: RecipeDetailState,
    showBack: Boolean,
    onAction: (RecipeDetailAction) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    if (showBack) {
                        IconButton(onClick = { onAction(RecipeDetailAction.OnBackClick) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                actions = {
                    if (state.recipe != null) {
                        SaveToggleButton(
                            isSaved = state.isSaved,
                            onToggle = { onAction(RecipeDetailAction.OnToggleSave) },
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        ContentCrossfade(
            targetState = state,
            contentKey = { it.isLoading to it.message },
        ) { shown ->
            when {
                shown.recipe != null -> RecipeDetailContent(
                    recipe = shown.recipe,
                    contentPadding = innerPadding,
                )

                shown.message != null -> MessageState(
                    message = shown.message,
                    onAction = onAction,
                    modifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                )

                else -> LoadingState(
                    label = stringResource(R.string.recipe_loading),
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun RecipeDetailContent(
    recipe: RecipeDetailUi,
    contentPadding: PaddingValues,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = DetailMaxWidth)
                .padding(bottom = SpacingLarge),
            verticalArrangement = Arrangement.spacedBy(SpacingMedium),
        ) {
            RecipeImage(
                url = recipe.imageUrl,
                contentDescription = recipe.imageDescription?.asString(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .heightIn(max = HeaderImageMaxHeight)
                    .aspectRatio(HEADER_IMAGE_ASPECT_RATIO),
            )
            Column(
                modifier = Modifier.padding(horizontal = SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(SpacingMedium),
            ) {
                Text(
                    text = recipe.title,
                    modifier = Modifier.semantics {
                        heading()
                        liveRegion = LiveRegionMode.Polite
                    },
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = recipe.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                RecipeFacts(
                    servingsLabel = recipe.servingsLabel,
                    dietaryLabels = recipe.dietaryLabels,
                )
                RecipeDetailSection(
                    heading = stringResource(R.string.recipe_ingredients),
                    itemSpacing = SpacingSmall,
                ) {
                    recipe.ingredients.forEach { ingredient ->
                        IngredientRow(
                            quantity = ingredient.quantity,
                            name = ingredient.name,
                        )
                    }
                }
                RecipeDetailSection(
                    heading = stringResource(R.string.recipe_instructions),
                    itemSpacing = SpacingMedium,
                ) {
                    recipe.steps.forEach { step ->
                        RecipeStepRow(
                            number = step.number,
                            text = step.text,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeDetailSection(
    heading: String,
    itemSpacing: Dp,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.padding(top = SpacingSmall),
        verticalArrangement = Arrangement.spacedBy(SpacingMedium),
    ) {
        SectionHeading(
            text = heading,
            style = MaterialTheme.typography.titleLarge,
        )
        Column(verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
            content()
        }
    }
}

@ScreenPreviews
@Composable
internal fun RecipeDetailScreenPreview() {
    RecipeDetailScreen(
        state = RecipeDetailState(recipe = sampleRecipeDetail, isLoading = false, isSaved = true),
        showBack = true,
        onAction = {},
    )
}

@ScreenPreviews
@Composable
private fun RecipeDetailScreenLongRecipePreview() {
    RecipeDetailScreen(
        state = RecipeDetailState(recipe = sampleLongRecipeDetail, isLoading = false),
        showBack = true,
        onAction = {},
    )
}

@ScreenPreviews
@Composable
private fun RecipeDetailScreenLoadingPreview() {
    RecipeDetailScreen(
        state = RecipeDetailState(),
        showBack = true,
        onAction = {},
    )
}

@ScreenPreviews
@Composable
private fun RecipeDetailScreenNotFoundPreview() {
    RecipeDetailScreen(
        state = RecipeDetailState(isLoading = false, message = DataError.Network.NOT_FOUND.toRecipeDetailMessage()),
        showBack = true,
        onAction = {},
    )
}

@ScreenPreviews
@Composable
private fun RecipeDetailScreenNoConnectionPreview() {
    RecipeDetailScreen(
        state = RecipeDetailState(isLoading = false, message = DataError.Network.NO_CONNECTION.toRecipeDetailMessage()),
        showBack = false,
        onAction = {},
    )
}

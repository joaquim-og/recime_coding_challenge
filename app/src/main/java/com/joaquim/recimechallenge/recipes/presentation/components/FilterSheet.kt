package com.joaquim.recimechallenge.recipes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.components.SectionHeading
import com.joaquim.recimechallenge.core.designsystem.components.SwitchRow
import com.joaquim.recimechallenge.core.designsystem.components.TermInputField
import com.joaquim.recimechallenge.core.designsystem.preview.ScreenPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingLarge
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingMedium
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingSmall
import com.joaquim.recimechallenge.core.presentation.asString
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListAction
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleFilteredState
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleFilters
import kotlinx.coroutines.launch

private val servingsOptions = listOf(2, 4, 6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    filters: RecipeQuery,
    savedOnly: Boolean,
    includeDraft: String,
    excludeDraft: String,
    showResultsLabel: String,
    onAction: (RecipeListAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = { onAction(RecipeListAction.OnDismissFilters) },
        modifier = modifier,
        sheetState = sheetState,
    ) {
        FilterSheetContent(
            filters = filters,
            savedOnly = savedOnly,
            includeDraft = includeDraft,
            excludeDraft = excludeDraft,
            showResultsLabel = showResultsLabel,
            onAction = onAction,
            onShowResults = {
                scope
                    .launch { sheetState.hide() }
                    .invokeOnCompletion { onAction(RecipeListAction.OnDismissFilters) }
            },
        )
    }
}

@Composable
fun FilterSheetContent(
    filters: RecipeQuery,
    savedOnly: Boolean,
    includeDraft: String,
    excludeDraft: String,
    showResultsLabel: String,
    onAction: (RecipeListAction) -> Unit,
    onShowResults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = SpacingLarge, end = SpacingLarge, bottom = SpacingLarge),
        verticalArrangement = Arrangement.spacedBy(SpacingMedium),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.filters_title),
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            TextButton(onClick = { onAction(RecipeListAction.OnClearFilters) }) {
                Text(text = stringResource(R.string.filters_clear_all))
            }
        }
        SwitchRow(
            label = stringResource(R.string.filter_vegetarian_only),
            checked = filters.vegetarian == true,
            onCheckedChange = { onAction(RecipeListAction.OnVegetarianChange(it)) },
        )
        SwitchRow(
            label = stringResource(R.string.filter_saved_only),
            checked = savedOnly,
            onCheckedChange = { onAction(RecipeListAction.OnSavedOnlyChange(it)) },
        )
        SectionHeading(text = stringResource(R.string.filter_servings))
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(SpacingSmall),
        ) {
            FilterChip(
                selected = filters.minServings == null,
                onClick = { onAction(RecipeListAction.OnMinServingsChange(null)) },
                label = { Text(text = stringResource(R.string.filter_servings_any)) },
                modifier = Modifier.semantics { role = Role.RadioButton },
            )
            servingsOptions.forEach { servings ->
                FilterChip(
                    selected = filters.minServings == servings,
                    onClick = { onAction(RecipeListAction.OnMinServingsChange(servings)) },
                    label = { Text(text = stringResource(R.string.filter_servings_at_least, servings)) },
                    modifier = Modifier.semantics { role = Role.RadioButton },
                )
            }
        }
        TermInputField(
            label = stringResource(R.string.filter_include_label),
            placeholder = stringResource(R.string.filter_include_placeholder),
            addLabel = stringResource(R.string.filter_add_ingredient),
            removeLabel = { stringResource(R.string.filter_remove_term, it) },
            draft = includeDraft,
            terms = filters.includeIngredients,
            onDraftChange = { onAction(RecipeListAction.OnIncludeDraftChange(it)) },
            onAdd = { onAction(RecipeListAction.OnAddInclude) },
            onRemoveTerm = { onAction(RecipeListAction.OnRemoveInclude(it)) },
        )
        TermInputField(
            label = stringResource(R.string.filter_exclude_label),
            placeholder = stringResource(R.string.filter_exclude_placeholder),
            addLabel = stringResource(R.string.filter_add_ingredient),
            removeLabel = { stringResource(R.string.filter_remove_term, it) },
            draft = excludeDraft,
            terms = filters.excludeIngredients,
            onDraftChange = { onAction(RecipeListAction.OnExcludeDraftChange(it)) },
            onAdd = { onAction(RecipeListAction.OnAddExclude) },
            onRemoveTerm = { onAction(RecipeListAction.OnRemoveExclude(it)) },
        )
        Button(
            onClick = onShowResults,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = showResultsLabel)
        }
    }
}

@ScreenPreviews
@Composable
internal fun FilterSheetContentPreview() {
    FilterSheetContent(
        filters = sampleFilters,
        savedOnly = true,
        includeDraft = "",
        excludeDraft = "",
        showResultsLabel = sampleFilteredState.showResultsLabel.asString(),
        onAction = {},
        onShowResults = {},
    )
}

@ScreenPreviews
@Composable
private fun FilterSheetContentNoFiltersPreview() {
    FilterSheetContent(
        filters = RecipeQuery(),
        savedOnly = false,
        includeDraft = "",
        excludeDraft = "",
        showResultsLabel = stringResource(R.string.filters_show_recipes),
        onAction = {},
        onShowResults = {},
    )
}

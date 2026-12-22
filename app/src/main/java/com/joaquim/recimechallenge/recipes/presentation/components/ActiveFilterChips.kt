package com.joaquim.recimechallenge.recipes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.components.RemovableChip
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_MEDIUM_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_SHORT_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingMedium
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingSmall
import com.joaquim.recimechallenge.core.designsystem.theme.standardTween
import com.joaquim.recimechallenge.core.presentation.asString
import com.joaquim.recimechallenge.recipes.presentation.list.ActiveFilterUi
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListAction
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleFilteredState

@Composable
fun ActiveFilterChips(
    filtersLabel: String,
    filters: List<ActiveFilterUi>,
    onAction: (RecipeListAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowState = rememberLazyListState()
    var shownFilters by remember { mutableStateOf(filters) }
    if (filters != shownFilters) {
        SideEffect {
            rowState.requestScrollToItem(0)
            shownFilters = filters
        }
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AssistChip(
            onClick = { onAction(RecipeListAction.OnOpenFilters) },
            label = { Text(text = filtersLabel) },
            modifier = Modifier.padding(start = SpacingMedium),
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_tune),
                    contentDescription = null,
                    modifier = Modifier.size(AssistChipDefaults.IconSize),
                )
            },
        )
        LazyRow(
            modifier = Modifier
                .weight(1f)
                .padding(start = SpacingSmall),
            state = rowState,
            contentPadding = PaddingValues(end = SpacingMedium),
            horizontalArrangement = Arrangement.spacedBy(SpacingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(items = filters, key = { it.onRemove.toString() }) { filter ->
                val label = filter.label.asString()
                RemovableChip(
                    label = label,
                    removeLabel = stringResource(R.string.filter_remove, label),
                    onRemove = { onAction(filter.onRemove) },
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

@ComponentPreviews
@Composable
private fun ActiveFilterChipsEmptyPreview() {
    ActiveFilterChips(
        filtersLabel = stringResource(R.string.filters_title),
        filters = emptyList(),
        onAction = {},
    )
}

@ComponentPreviews
@Composable
private fun ActiveFilterChipsActivePreview() {
    ActiveFilterChips(
        filtersLabel = sampleFilteredState.filtersLabel.asString(),
        filters = sampleFilteredState.activeFilters,
        onAction = {},
    )
}

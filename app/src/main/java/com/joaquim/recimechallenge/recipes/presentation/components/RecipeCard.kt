package com.joaquim.recimechallenge.recipes.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_SHORT_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.SelectedBorderWidth
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingExtraSmall
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingMedium
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingSmall
import com.joaquim.recimechallenge.core.designsystem.theme.standardTween
import com.joaquim.recimechallenge.recipes.presentation.model.RecipeCardUi
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleRecipeCards

private const val CARD_IMAGE_ASPECT_RATIO = 16f / 9f
private const val CARD_TEXT_MAX_LINES = 2
private val SavedMarkIconSize = 20.dp

@Composable
fun RecipeCard(
    recipe: RecipeCardUi,
    onClickLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        modifier = if (recipe.isSelected) {
            modifier.border(SelectedBorderWidth, MaterialTheme.colorScheme.primary, CardDefaults.elevatedShape)
        } else {
            modifier
        },
        colors = if (recipe.isSelected) {
            CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.elevatedCardColors()
        },
    ) {
        Column(
            modifier = Modifier
                .clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
                .semantics { if (recipe.isSelected) selected = true },
        ) {
            Box {
                RecipeImage(
                    url = recipe.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(CARD_IMAGE_ASPECT_RATIO),
                )
                SavedMark(
                    visible = recipe.isSaved,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(SpacingSmall),
                )
            }
            Column(
                modifier = Modifier.padding(SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(SpacingSmall),
            ) {
                Text(
                    text = recipe.title,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = CARD_TEXT_MAX_LINES,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = recipe.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = CARD_TEXT_MAX_LINES,
                    style = MaterialTheme.typography.bodyMedium,
                )
                RecipeFacts(
                    servingsLabel = recipe.servingsLabel,
                    dietaryLabels = recipe.dietaryLabels,
                )
            }
        }
    }
}

@Composable
private fun SavedMark(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(standardTween(MOTION_DURATION_SHORT_MILLIS)) + scaleIn(standardTween(MOTION_DURATION_SHORT_MILLIS)),
        exit = fadeOut(standardTween(MOTION_DURATION_SHORT_MILLIS)) + scaleOut(standardTween(MOTION_DURATION_SHORT_MILLIS)),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_bookmark),
                contentDescription = stringResource(R.string.recipe_saved),
                modifier = Modifier
                    .padding(SpacingExtraSmall)
                    .size(SavedMarkIconSize),
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun RecipeCardPreview() {
    RecipeCard(
        recipe = sampleRecipeCards.first(),
        onClickLabel = stringResource(R.string.recipe_open),
        onClick = {},
    )
}

@ComponentPreviews
@Composable
private fun RecipeCardSavedPreview() {
    RecipeCard(
        recipe = sampleRecipeCards.first().copy(isSaved = true),
        onClickLabel = stringResource(R.string.recipe_open),
        onClick = {},
    )
}

@ComponentPreviews
@Composable
private fun RecipeCardSelectedPreview() {
    RecipeCard(
        recipe = sampleRecipeCards.first().copy(isSelected = true, isSaved = true),
        onClickLabel = stringResource(R.string.recipe_open),
        onClick = {},
    )
}

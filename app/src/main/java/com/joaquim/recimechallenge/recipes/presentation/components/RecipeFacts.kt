package com.joaquim.recimechallenge.recipes.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingExtraSmall
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingSmall
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.core.presentation.asString
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleRecipeCards

@Composable
fun RecipeFacts(
    servingsLabel: UiText,
    dietaryLabels: List<UiText>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(SpacingSmall),
        verticalArrangement = Arrangement.spacedBy(SpacingSmall),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = servingsLabel.asString(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        dietaryLabels.forEach { label ->
            Text(
                text = label.asString(),
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.small)
                    .padding(horizontal = SpacingSmall, vertical = SpacingExtraSmall),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun RecipeFactsPreview() {
    val recipe = sampleRecipeCards.first()
    RecipeFacts(
        servingsLabel = recipe.servingsLabel,
        dietaryLabels = recipe.dietaryLabels,
    )
}

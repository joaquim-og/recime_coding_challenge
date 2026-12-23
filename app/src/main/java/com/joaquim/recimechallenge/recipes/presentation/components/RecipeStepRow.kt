package com.joaquim.recimechallenge.recipes.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingMedium
import com.joaquim.recimechallenge.core.designsystem.theme.bodyReading
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleRecipeDetail

@Composable
fun RecipeStepRow(
    number: String,
    text: String,
    modifier: Modifier = Modifier,
) {
    val textStyle = MaterialTheme.typography.bodyReading
    val firstLineHeight = with(LocalDensity.current) { textStyle.fontSize.toDp() * textStyle.lineHeight.value }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(SpacingMedium),
    ) {
        Box(
            modifier = Modifier
                .size(firstLineHeight)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = textStyle,
        )
    }
}

@ComponentPreviews
@Composable
private fun RecipeStepRowPreview() {
    val step = sampleRecipeDetail.steps.first()
    RecipeStepRow(
        number = step.number,
        text = step.text,
    )
}

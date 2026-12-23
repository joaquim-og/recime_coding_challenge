package com.joaquim.recimechallenge.recipes.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.recipes.presentation.preview.sampleRecipeDetail

@Composable
fun IngredientRow(
    quantity: String,
    name: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(quantity) }
            append(' ')
            append(name)
        },
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge,
    )
}

@ComponentPreviews
@Composable
private fun IngredientRowPreview() {
    val ingredient = sampleRecipeDetail.ingredients.last()
    IngredientRow(
        quantity = ingredient.quantity,
        name = ingredient.name,
    )
}

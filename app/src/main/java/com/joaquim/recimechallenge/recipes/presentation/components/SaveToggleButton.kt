package com.joaquim.recimechallenge.recipes.presentation.components

import androidx.compose.animation.Crossfade
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_SHORT_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.standardTween

@Composable
fun SaveToggleButton(
    isSaved: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(if (isSaved) R.string.recipe_remove_saved else R.string.recipe_save)
    val savedState = stringResource(if (isSaved) R.string.recipe_saved else R.string.recipe_not_saved)
    IconToggleButton(
        checked = isSaved,
        onCheckedChange = { onToggle() },
        modifier = modifier.semantics {
            contentDescription = label
            stateDescription = savedState
        },
    ) {
        Crossfade(
            targetState = isSaved,
            animationSpec = standardTween(MOTION_DURATION_SHORT_MILLIS),
        ) { saved ->
            Icon(
                painter = painterResource(if (saved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
                contentDescription = null,
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun SaveToggleButtonPreview() {
    SaveToggleButton(
        isSaved = false,
        onToggle = {},
    )
}

@ComponentPreviews
@Composable
private fun SaveToggleButtonSavedPreview() {
    SaveToggleButton(
        isSaved = true,
        onToggle = {},
    )
}

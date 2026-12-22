package com.joaquim.recimechallenge.core.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_MEDIUM_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.standardTween

private const val TRANSITION_LABEL = "ContentCrossfade"

@Composable
fun <S> ContentCrossfade(
    targetState: S,
    contentKey: (S) -> Any?,
    modifier: Modifier = Modifier,
    content: @Composable (S) -> Unit,
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            fadeIn(standardTween(MOTION_DURATION_MEDIUM_MILLIS)) togetherWith
                fadeOut(standardTween(MOTION_DURATION_MEDIUM_MILLIS))
        },
        label = TRANSITION_LABEL,
        contentKey = contentKey,
    ) { state ->
        content(state)
    }
}

package com.joaquim.recimechallenge.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.joaquim.recimechallenge.core.designsystem.preview.PREVIEW_LOADING_LABEL
import com.joaquim.recimechallenge.core.designsystem.preview.ScreenPreviews

@Composable
fun LoadingState(
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.semantics {
                contentDescription = label
                liveRegion = LiveRegionMode.Polite
            },
        )
    }
}

@ScreenPreviews
@Composable
private fun LoadingStatePreview() {
    LoadingState(label = PREVIEW_LOADING_LABEL)
}

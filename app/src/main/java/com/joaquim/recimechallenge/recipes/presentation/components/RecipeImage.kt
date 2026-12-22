package com.joaquim.recimechallenge.recipes.presentation.components

import android.animation.ValueAnimator
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_SHORT_MILLIS

private val PlaceholderIconSize = 48.dp
private val PreviewImageSize = 160.dp

@Composable
fun RecipeImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    var hasFailed by remember(url) { mutableStateOf(false) }
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_restaurant),
            contentDescription = null,
            modifier = Modifier.size(PlaceholderIconSize),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AsyncImage(
            model = ImageRequest
                .Builder(LocalPlatformContext.current)
                .data(url)
                .apply { if (ValueAnimator.areAnimatorsEnabled()) crossfade(MOTION_DURATION_SHORT_MILLIS) }
                .build(),
            contentDescription = contentDescription.takeUnless { hasFailed },
            modifier = Modifier.matchParentSize(),
            onError = { hasFailed = true },
            contentScale = ContentScale.Crop,
        )
    }
}

@ComponentPreviews
@Composable
private fun RecipeImagePreview() {
    RecipeImage(
        url = null,
        contentDescription = null,
        modifier = Modifier.size(PreviewImageSize),
    )
}

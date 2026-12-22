package com.joaquim.recimechallenge.core.designsystem.preview

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.PreviewWrapperProvider
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePainter
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.joaquim.recimechallenge.core.designsystem.theme.AppTheme

@OptIn(ExperimentalCoilApi::class)
private val PlaceholderOnlyImages = AsyncImagePreviewHandler { _, _ -> AsyncImagePainter.State.Empty }

@OptIn(ExperimentalCoilApi::class)
@Composable
fun AppPreviewSurface(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides PlaceholderOnlyImages) {
        AppTheme {
            Surface(content = content)
        }
    }
}

class AppPreviewWrapper : PreviewWrapperProvider {
    @Composable
    override fun Wrap(content: @Composable () -> Unit) {
        AppPreviewSurface(content)
    }
}

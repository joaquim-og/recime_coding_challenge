package com.joaquim.recimechallenge.testutil

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import com.github.takahirom.roborazzi.captureRoboImage
import com.joaquim.recimechallenge.core.designsystem.preview.AppPreviewSurface

const val NIGHT_QUALIFIER = "+night"

fun capturePreview(preview: @Composable () -> Unit) {
    captureRoboImage {
        CompositionLocalProvider(LocalInspectionMode provides true) {
            AppPreviewSurface(preview)
        }
    }
}

package com.joaquim.recimechallenge.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.em

private const val READING_LINE_HEIGHT_EM = 1.75f

val Typography.bodyReading: TextStyle
    get() = bodyLarge.copy(lineHeight = READING_LINE_HEIGHT_EM.em)

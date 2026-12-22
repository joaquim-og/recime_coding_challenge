package com.joaquim.recimechallenge.core.designsystem.theme

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween

const val MOTION_DURATION_SHORT_MILLIS = 200
const val MOTION_DURATION_MEDIUM_MILLIS = 300

val MotionEasingStandard: Easing = FastOutSlowInEasing

fun <T> standardTween(durationMillis: Int): TweenSpec<T> = tween(durationMillis = durationMillis, easing = MotionEasingStandard)

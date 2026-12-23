package com.joaquim.recimechallenge.core.presentation

import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources

sealed interface UiText {
    data class StringResource(
        @StringRes val id: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    data class PluralResource(
        @PluralsRes val id: Int,
        val count: Int,
        val args: List<Any> = emptyList(),
    ) : UiText
}

@Composable
fun UiText.asString(): String = asString(LocalResources.current)

fun UiText.asString(resources: Resources): String = when (this) {
    is UiText.StringResource -> resources.getString(id, *args.toTypedArray())
    is UiText.PluralResource -> resources.getQuantityString(id, count, *args.toTypedArray())
}

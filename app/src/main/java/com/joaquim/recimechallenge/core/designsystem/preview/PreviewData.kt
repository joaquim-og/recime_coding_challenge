package com.joaquim.recimechallenge.core.designsystem.preview

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.presentation.MessageUi
import com.joaquim.recimechallenge.core.presentation.UiText

internal const val PREVIEW_LOADING_LABEL = "Loading"
internal const val PREVIEW_LABEL = "Label"
internal const val PREVIEW_PLACEHOLDER = "Placeholder"
internal const val PREVIEW_TEXT = "Sample text"
internal const val PREVIEW_ACTION_LABEL = "Action"

internal val previewTerms = listOf("First", "Second")

internal val previewMessage = MessageUi(
    title = UiText.StringResource(R.string.error_no_connection_title),
    body = UiText.StringResource(R.string.error_no_connection_body),
    actionLabel = UiText.StringResource(R.string.action_try_again),
    action = Unit,
)

package com.joaquim.recimechallenge.recipes.presentation.detail

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.presentation.MessageUi
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.core.presentation.toMessageUi

internal val selectRecipeMessage = MessageUi<RecipeDetailAction>(
    title = UiText.StringResource(R.string.recipe_select_title),
    body = UiText.StringResource(R.string.recipe_select_body),
)

internal fun DataError.Local.toSavedUpdateFailedMessage(): UiText = when (this) {
    DataError.Local.DISK_FULL -> UiText.StringResource(R.string.saved_storage_full)
    DataError.Local.UNKNOWN -> UiText.StringResource(R.string.saved_update_failed)
}

internal fun DataError.Network.toRecipeDetailMessage(): MessageUi<RecipeDetailAction> {
    val message = toMessageUi(
        title = UiText.StringResource(R.string.recipe_error_title),
        retryAction = RecipeDetailAction.OnRetry,
    )
    return if (this == DataError.Network.NOT_FOUND) {
        message.copy(body = UiText.StringResource(R.string.recipe_not_found_body))
    } else {
        message
    }
}

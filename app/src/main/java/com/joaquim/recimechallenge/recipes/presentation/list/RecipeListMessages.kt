package com.joaquim.recimechallenge.recipes.presentation.list

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.presentation.MessageUi
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.core.presentation.toMessageUi

internal val emptyCatalogMessage = MessageUi<RecipeListAction>(
    title = UiText.StringResource(R.string.recipes_empty_title),
    body = UiText.StringResource(R.string.recipes_empty_body),
)

internal val noResultsMessage = MessageUi<RecipeListAction>(
    title = UiText.StringResource(R.string.recipes_no_results_title),
    body = UiText.StringResource(R.string.recipes_no_results_body),
    actionLabel = UiText.StringResource(R.string.action_clear_filters),
    action = RecipeListAction.OnClearAll,
)

internal fun DataError.toRecipeListMessage(): MessageUi<RecipeListAction> = toMessageUi(
    title = UiText.StringResource(R.string.recipes_error_title),
    retryAction = RecipeListAction.OnRetry,
)

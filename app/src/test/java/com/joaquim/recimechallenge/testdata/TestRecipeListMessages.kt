package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.presentation.MessageUi
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListAction

val emptyCatalogMessageUi = MessageUi<RecipeListAction>(
    title = UiText.StringResource(R.string.recipes_empty_title),
    body = UiText.StringResource(R.string.recipes_empty_body),
)

val noResultsMessageUi = MessageUi<RecipeListAction>(
    title = UiText.StringResource(R.string.recipes_no_results_title),
    body = UiText.StringResource(R.string.recipes_no_results_body),
    actionLabel = UiText.StringResource(R.string.action_clear_filters),
    action = RecipeListAction.OnClearAll,
)

val noSavedRecipesMessageUi = MessageUi<RecipeListAction>(
    title = UiText.StringResource(R.string.saved_empty_title),
    body = UiText.StringResource(R.string.saved_empty_body),
    actionLabel = UiText.StringResource(R.string.action_show_all_recipes),
    action = RecipeListAction.OnSavedOnlyChange(false),
)

val serverErrorMessageUi = recipeListRetryMessage(R.string.recipes_error_title, R.string.error_server_body)

val noConnectionMessageUi = recipeListRetryMessage(R.string.error_no_connection_title, R.string.error_no_connection_body)

val otherErrorMessages = mapOf(
    DataError.Network.BAD_REQUEST to recipeListRetryMessage(R.string.recipes_error_title, R.string.error_bad_request_body),
    DataError.Network.NOT_FOUND to serverErrorMessageUi,
    DataError.Network.SERIALIZATION to recipeListRetryMessage(R.string.recipes_error_title, R.string.error_serialization_body),
    DataError.Network.UNKNOWN to serverErrorMessageUi,
)

private fun recipeListRetryMessage(
    title: Int,
    body: Int,
) = MessageUi(
    title = UiText.StringResource(title),
    body = UiText.StringResource(body),
    actionLabel = UiText.StringResource(R.string.action_try_again),
    action = RecipeListAction.OnRetry,
)

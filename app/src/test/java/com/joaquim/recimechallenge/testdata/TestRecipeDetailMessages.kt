package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.presentation.MessageUi
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.recipes.presentation.detail.RecipeDetailAction

val recipeServerErrorMessageUi = recipeDetailRetryMessage(R.string.recipe_error_title, R.string.error_server_body)

val recipeNotFoundMessageUi = recipeDetailRetryMessage(R.string.recipe_error_title, R.string.recipe_not_found_body)

val recipeNoConnectionMessageUi = recipeDetailRetryMessage(R.string.error_no_connection_title, R.string.error_no_connection_body)

val savedRecipesErrorText: UiText = UiText.StringResource(R.string.saved_update_failed)

val savedStorageFullText: UiText = UiText.StringResource(R.string.saved_storage_full)

private fun recipeDetailRetryMessage(
    title: Int,
    body: Int,
) = MessageUi(
    title = UiText.StringResource(title),
    body = UiText.StringResource(body),
    actionLabel = UiText.StringResource(R.string.action_try_again),
    action = RecipeDetailAction.OnRetry,
)

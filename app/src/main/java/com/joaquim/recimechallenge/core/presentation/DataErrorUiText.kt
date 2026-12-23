package com.joaquim.recimechallenge.core.presentation

import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.domain.DataError

fun DataError.Network.toUiText(): UiText = UiText.StringResource(
    when (this) {
        DataError.Network.NO_CONNECTION -> R.string.error_no_connection_body

        DataError.Network.BAD_REQUEST -> R.string.error_bad_request_body

        DataError.Network.SERIALIZATION -> R.string.error_serialization_body

        DataError.Network.NOT_FOUND,
        DataError.Network.SERVER_ERROR,
        DataError.Network.UNKNOWN,
            -> R.string.error_server_body
    },
)

fun <A> DataError.Network.toMessageUi(
    title: UiText,
    retryAction: A,
): MessageUi<A> = MessageUi(
    title = if (this == DataError.Network.NO_CONNECTION) UiText.StringResource(R.string.error_no_connection_title) else title,
    body = toUiText(),
    actionLabel = UiText.StringResource(R.string.action_try_again),
    action = retryAction,
)

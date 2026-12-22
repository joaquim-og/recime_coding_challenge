package com.joaquim.recimechallenge.core.presentation

data class MessageUi<out A>(
    val title: UiText,
    val body: UiText,
    val actionLabel: UiText? = null,
    val action: A? = null,
)

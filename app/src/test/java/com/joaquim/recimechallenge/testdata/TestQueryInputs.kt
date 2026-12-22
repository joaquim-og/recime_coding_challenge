package com.joaquim.recimechallenge.testdata

import com.joaquim.recimechallenge.core.presentation.SUBSCRIPTION_TIMEOUT_MILLIS

const val BLANK = "  "
const val UNKNOWN_RECIPE_ID = "missing"
const val RECIPE_ID_WITH_SLASH = "a/b"
const val UNKNOWN_RESOURCE = "other"
const val NO_MATCH_TEXT = "zzzz"
const val WITHIN_DEBOUNCE_MILLIS = 100L
const val AFTER_SUBSCRIPTION_TIMEOUT_MILLIS = SUBSCRIPTION_TIMEOUT_MILLIS + 1

val unknownParameter = "sort" to "rating"
val invalidVegetarianValues = listOf("yes", "TRUE", "")
val invalidServingsValues = listOf("0", "-2", "four", "2.5")

fun String.padded(): String = BLANK + this + BLANK

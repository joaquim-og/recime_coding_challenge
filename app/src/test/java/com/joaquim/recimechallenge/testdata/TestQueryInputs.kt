package com.joaquim.recimechallenge.testdata

const val EMPTY = ""
const val BLANK = "  "
const val UNKNOWN_RECIPE_ID = "missing"
const val RECIPE_ID_WITH_SLASH = "a/b"
const val UNKNOWN_RESOURCE = "other"

val unknownParameter = "sort" to "rating"
val invalidVegetarianValues = listOf("yes", "TRUE", EMPTY)
val invalidServingsValues = listOf("0", "-2", "four", "2.5")

fun String.padded(): String = BLANK + this + BLANK

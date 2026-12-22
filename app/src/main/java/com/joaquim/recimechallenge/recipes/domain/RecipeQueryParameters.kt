package com.joaquim.recimechallenge.recipes.domain

internal const val TEXT_PARAM = "q"
internal const val VEGETARIAN_PARAM = "vegetarian"
internal const val SERVINGS_PARAM = "servings"
internal const val INCLUDE_PARAM = "include"
internal const val EXCLUDE_PARAM = "exclude"

private const val MIN_SERVINGS = 1

fun RecipeQuery.toQueryParameters(): List<Pair<String, String>> = buildList {
    if (text.isNotBlank()) add(TEXT_PARAM to text.trim())
    vegetarian?.let { add(VEGETARIAN_PARAM to it.toString()) }
    minServings?.let { add(SERVINGS_PARAM to it.toString()) }
    includeIngredients.normalizedTerms().forEach { add(INCLUDE_PARAM to it) }
    excludeIngredients.normalizedTerms().forEach { add(EXCLUDE_PARAM to it) }
}

fun parseRecipeQuery(params: Map<String, List<String>>): RecipeQuery? {
    val vegetarian =
        params[VEGETARIAN_PARAM]?.firstOrNull()?.let { value ->
            value.toBooleanStrictOrNull() ?: return null
        }
    val minServings =
        params[SERVINGS_PARAM]?.firstOrNull()?.let { value ->
            value.toIntOrNull()?.takeIf { it >= MIN_SERVINGS } ?: return null
        }
    return RecipeQuery(
        text = params[TEXT_PARAM]?.firstOrNull().orEmpty().trim(),
        vegetarian = vegetarian,
        minServings = minServings,
        includeIngredients = params[INCLUDE_PARAM].orEmpty().normalizedTerms(),
        excludeIngredients = params[EXCLUDE_PARAM].orEmpty().normalizedTerms(),
    )
}

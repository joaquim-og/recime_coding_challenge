package com.joaquim.recimechallenge.recipes.domain

internal const val TEXT_PARAM = "q"
internal const val VEGETARIAN_PARAM = "vegetarian"
internal const val SERVINGS_PARAM = "servings"
internal const val INCLUDE_PARAM = "include"
internal const val EXCLUDE_PARAM = "exclude"

private const val MIN_SERVINGS = 1

data class RecipeQuery(
    val text: String = "",
    val vegetarian: Boolean? = null,
    val minServings: Int? = null,
    val includeIngredients: List<String> = emptyList(),
    val excludeIngredients: List<String> = emptyList(),
)

fun Recipe.matches(query: RecipeQuery): Boolean {
    val text = query.text.trim()
    val isVegetarian = DietaryAttribute.VEGETARIAN in dietaryAttributes
    return (text.isEmpty() || containsText(text)) &&
        (query.vegetarian == null || query.vegetarian == isVegetarian) &&
        (query.minServings == null || servings >= query.minServings) &&
        query.includeIngredients.normalizedTerms().all { hasIngredient(it) } &&
        query.excludeIngredients.normalizedTerms().none { hasIngredient(it) }
}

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

private fun Recipe.containsText(text: String): Boolean = title.contains(text, ignoreCase = true) ||
    description.contains(text, ignoreCase = true) ||
    instructions.any { it.contains(text, ignoreCase = true) }

private fun Recipe.hasIngredient(term: String): Boolean = ingredients.any { it.name.contains(term, ignoreCase = true) }

private fun List<String>.normalizedTerms(): List<String> = map { it.trim() }
    .filter { it.isNotEmpty() }
    .distinctBy { it.lowercase() }

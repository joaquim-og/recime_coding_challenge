package com.joaquim.recimechallenge.recipes.domain

fun Recipe.matches(query: RecipeQuery): Boolean {
    val text = query.text.trim()
    val isVegetarian = DietaryAttribute.VEGETARIAN in dietaryAttributes
    return (text.isEmpty() || containsText(text)) &&
        (query.vegetarian == null || query.vegetarian == isVegetarian) &&
        (query.minServings == null || servings >= query.minServings) &&
        query.includeIngredients.normalizedTerms().all { hasIngredient(it) } &&
        query.excludeIngredients.normalizedTerms().none { hasIngredient(it) }
}

private fun Recipe.containsText(text: String): Boolean = title.contains(text, ignoreCase = true) ||
    description.contains(text, ignoreCase = true) ||
    instructions.any { it.contains(text, ignoreCase = true) }

private fun Recipe.hasIngredient(term: String): Boolean = ingredients.any { it.name.contains(term, ignoreCase = true) }

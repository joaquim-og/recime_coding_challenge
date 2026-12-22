package com.joaquim.recimechallenge.testutil

import com.joaquim.recimechallenge.recipes.domain.DietaryAttribute
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.domain.matches

fun List<Pair<String, String>>.grouped(): Map<String, List<String>> = groupBy({ it.first }, { it.second })

fun List<Recipe>.countWith(attribute: DietaryAttribute): Int = count { attribute in it.dietaryAttributes }

fun List<Recipe>.matching(query: RecipeQuery): List<Recipe> = filter { it.matches(query) }

package com.joaquim.recimechallenge.recipes.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.joaquim.recimechallenge.testdata.BLANK
import com.joaquim.recimechallenge.testdata.EMPTY
import com.joaquim.recimechallenge.testdata.garlic
import com.joaquim.recimechallenge.testdata.invalidServingsValues
import com.joaquim.recimechallenge.testdata.invalidVegetarianValues
import com.joaquim.recimechallenge.testdata.lemon
import com.joaquim.recimechallenge.testdata.lentilSoup
import com.joaquim.recimechallenge.testdata.muesli
import com.joaquim.recimechallenge.testdata.padded
import com.joaquim.recimechallenge.testdata.peanuts
import com.joaquim.recimechallenge.testdata.roastChicken
import com.joaquim.recimechallenge.testdata.unknownParameter
import com.joaquim.recimechallenge.testdata.wholeChicken
import org.junit.Test

class RecipeQueryParamsTest {
    @Test
    fun `every field round-trips through the parameters`() {
        val queries =
            listOf(
                RecipeQuery(),
                RecipeQuery(text = lentilSoup.title),
                RecipeQuery(vegetarian = true),
                RecipeQuery(vegetarian = false),
                RecipeQuery(minServings = muesli.servings),
                RecipeQuery(includeIngredients = listOf(garlic.name, lemon.name)),
                RecipeQuery(excludeIngredients = listOf(peanuts.name)),
                RecipeQuery(
                    text = muesli.description,
                    vegetarian = false,
                    minServings = roastChicken.servings,
                    includeIngredients = listOf(garlic.name, wholeChicken.name),
                    excludeIngredients = listOf(peanuts.name, lemon.name),
                ),
            )

        queries.forEach { query ->
            assertThat(parseRecipeQuery(query.toQueryParameters().grouped())).isEqualTo(query)
        }
    }

    @Test
    fun `an empty query sends no parameters`() {
        assertThat(RecipeQuery(text = BLANK, includeIngredients = listOf(BLANK)).toQueryParameters()).isEmpty()
    }

    @Test
    fun `include is repeated once per term`() {
        val parameters = RecipeQuery(includeIngredients = listOf(garlic.name, lemon.name)).toQueryParameters()

        assertThat(parameters).containsExactly(INCLUDE_PARAM to garlic.name, INCLUDE_PARAM to lemon.name)
    }

    @Test
    fun `text and terms are trimmed, blank terms dropped and duplicates collapsed ignoring case`() {
        val query =
            parseRecipeQuery(
                mapOf(
                    TEXT_PARAM to listOf(lentilSoup.title.padded()),
                    INCLUDE_PARAM to listOf(garlic.name.padded(), garlic.name.lowercase(), EMPTY),
                    EXCLUDE_PARAM to listOf(BLANK, peanuts.name, peanuts.name.uppercase()),
                ),
            )

        assertThat(query).isEqualTo(
            RecipeQuery(text = lentilSoup.title, includeIngredients = listOf(garlic.name), excludeIngredients = listOf(peanuts.name)),
        )
    }

    @Test
    fun `invalid vegetarian or servings values are rejected`() {
        val invalid = invalidVegetarianValues.map { VEGETARIAN_PARAM to it } + invalidServingsValues.map { SERVINGS_PARAM to it }

        invalid.forEach { (name, value) ->
            assertThat(parseRecipeQuery(mapOf(name to listOf(value))), "$name=$value").isNull()
        }
    }

    @Test
    fun `unknown parameters are ignored`() {
        val servings = roastChicken.servings
        val query = parseRecipeQuery(listOf(unknownParameter, SERVINGS_PARAM to servings.toString()).grouped())

        assertThat(query).isEqualTo(RecipeQuery(minServings = servings))
    }

    private fun List<Pair<String, String>>.grouped(): Map<String, List<String>> = groupBy({ it.first }, { it.second })
}

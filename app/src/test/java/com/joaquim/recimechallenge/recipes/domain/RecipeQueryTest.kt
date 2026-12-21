package com.joaquim.recimechallenge.recipes.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.joaquim.recimechallenge.testdata.BLANK
import com.joaquim.recimechallenge.testdata.carrots
import com.joaquim.recimechallenge.testdata.garlic
import com.joaquim.recimechallenge.testdata.lemon
import com.joaquim.recimechallenge.testdata.lentilSoup
import com.joaquim.recimechallenge.testdata.muesli
import com.joaquim.recimechallenge.testdata.padded
import com.joaquim.recimechallenge.testdata.peanuts
import com.joaquim.recimechallenge.testdata.roastChicken
import com.joaquim.recimechallenge.testdata.shakshuka
import com.joaquim.recimechallenge.testdata.testRecipes
import org.junit.Test

class RecipeQueryTest {
    private data class Case(
        val name: String,
        val query: RecipeQuery,
        val expected: List<Recipe>,
    )

    private val cases =
        listOf(
            Case("empty query returns everything in order", RecipeQuery(), testRecipes),
            Case("blank text is no constraint", RecipeQuery(text = BLANK), testRecipes),
            Case("text matches the title", RecipeQuery(text = roastChicken.title), listOf(roastChicken)),
            Case("text matches the description", RecipeQuery(text = lentilSoup.description), listOf(lentilSoup)),
            Case("text matches only an instruction step", RecipeQuery(text = muesli.instructions.first()), listOf(muesli)),
            Case("text is trimmed and case-insensitive", RecipeQuery(text = muesli.description.uppercase().padded()), listOf(muesli)),
            Case("text does not search ingredient names", RecipeQuery(text = carrots.name), emptyList()),
            Case("vegetarian only", RecipeQuery(vegetarian = true), listOf(shakshuka, lentilSoup, muesli)),
            Case("non-vegetarian only", RecipeQuery(vegetarian = false), listOf(roastChicken)),
            Case("servings boundary: N includes a recipe serving N", RecipeQuery(minServings = lentilSoup.servings), listOf(shakshuka, roastChicken, lentilSoup)),
            Case("servings boundary: N+1 excludes a recipe serving N", RecipeQuery(minServings = lentilSoup.servings + 1), listOf(roastChicken)),
            Case(
                "include is a case-insensitive substring",
                RecipeQuery(includeIngredients = listOf(garlic.name.uppercase())),
                listOf(roastChicken, lentilSoup),
            ),
            Case("include needs every term", RecipeQuery(includeIngredients = listOf(garlic.name, lemon.name)), listOf(roastChicken)),
            Case(
                "include terms are trimmed and blanks dropped",
                RecipeQuery(includeIngredients = listOf(lemon.name.padded(), BLANK)),
                listOf(roastChicken),
            ),
            Case(
                "exclude removes any match, as a case-insensitive substring",
                RecipeQuery(excludeIngredients = listOf(peanuts.name.uppercase(), garlic.name)),
                listOf(shakshuka),
            ),
            Case(
                "same term in include and exclude gives nothing",
                RecipeQuery(includeIngredients = listOf(garlic.name), excludeIngredients = listOf(garlic.name)),
                emptyList(),
            ),
            Case(
                "filters combine with AND",
                RecipeQuery(
                    text = lentilSoup.title,
                    vegetarian = true,
                    minServings = lentilSoup.servings,
                    includeIngredients = listOf(garlic.name),
                    excludeIngredients = listOf(peanuts.name),
                ),
                listOf(lentilSoup),
            ),
            Case(
                "one failing filter rejects the recipe",
                RecipeQuery(vegetarian = true, minServings = lentilSoup.servings, includeIngredients = listOf(lemon.name)),
                emptyList(),
            ),
        )

    @Test
    fun `matches follows the search contract`() {
        cases.forEach { case ->
            assertThat(testRecipes.filter { it.matches(case.query) }, case.name).isEqualTo(case.expected)
        }
    }
}

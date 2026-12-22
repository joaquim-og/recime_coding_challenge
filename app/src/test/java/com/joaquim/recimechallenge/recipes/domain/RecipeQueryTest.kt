package com.joaquim.recimechallenge.recipes.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.joaquim.recimechallenge.testdata.recipeQueryCases
import com.joaquim.recimechallenge.testdata.testRecipes
import org.junit.Test

class RecipeQueryTest {
    @Test
    fun `matches follows the search contract`() {
        recipeQueryCases.forEach { case ->
            assertThat(testRecipes.filter { it.matches(case.query) }, case.name).isEqualTo(case.expected)
        }
    }
}

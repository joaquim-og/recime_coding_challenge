package com.joaquim.recimechallenge.recipes.data

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isBetween
import assertk.assertions.isEmpty
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isNotEmpty
import com.joaquim.recimechallenge.recipes.domain.DietaryAttribute
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.domain.matches
import com.joaquim.recimechallenge.testdata.ASSET_URL_PREFIX
import com.joaquim.recimechallenge.testdata.DATASET_ASSETS_DIR
import com.joaquim.recimechallenge.testdata.DATASET_COMMON_INGREDIENT
import com.joaquim.recimechallenge.testdata.DATASET_INSTRUCTION_ONLY_WORD
import com.joaquim.recimechallenge.testdata.DATASET_PAIRED_INGREDIENT
import com.joaquim.recimechallenge.testdata.datasetAccentedWords
import com.joaquim.recimechallenge.testdata.datasetDtos
import com.joaquim.recimechallenge.testdata.datasetIdFormat
import com.joaquim.recimechallenge.testdata.datasetNutIngredients
import com.joaquim.recimechallenge.testdata.datasetRecipes
import com.joaquim.recimechallenge.testdata.datasetRequiredServings
import com.joaquim.recimechallenge.testutil.countWith
import com.joaquim.recimechallenge.testutil.matching
import org.junit.Test
import java.io.File

class DatasetCoverageTest {
    @Test
    fun `has 20 to 30 recipes with unique ids and titles`() {
        assertThat(datasetRecipes.size).isBetween(20, 30)
        assertThat(datasetRecipes.map { it.id }.distinct()).hasSize(datasetRecipes.size)
        assertThat(datasetRecipes.map { it.title }.distinct()).hasSize(datasetRecipes.size)
        assertThat(datasetRecipes.filterNot { datasetIdFormat.matches(it.id) }).isEmpty()
    }

    @Test
    fun `every recipe is complete`() {
        datasetRecipes.forEach { recipe ->
            val texts =
                buildList {
                    addAll(listOf(recipe.title, recipe.description))
                    addAll(recipe.instructions)
                    recipe.ingredients.flatMapTo(this) { listOf(it.name, it.quantity) }
                }
            assertThat(texts.filter { it.isBlank() }, recipe.id).isEmpty()
            assertThat(recipe.ingredients, recipe.id).isNotEmpty()
            assertThat(recipe.instructions.size, recipe.id).isGreaterThanOrEqualTo(2)
            assertThat(recipe.servings, recipe.id).isGreaterThanOrEqualTo(1)
        }
    }

    @Test
    fun `every dietary value in the file is one the app knows`() {
        datasetDtos.zip(datasetRecipes).forEach { (dto, recipe) ->
            assertThat(recipe.dietaryAttributes, dto.id).hasSize(dto.dietaryAttributes.size)
        }
    }

    @Test
    fun `dietary attributes are spread and vegan implies vegetarian`() {
        assertThat(datasetRecipes.countWith(DietaryAttribute.VEGETARIAN)).isGreaterThanOrEqualTo(10)
        assertThat(datasetRecipes.size - datasetRecipes.countWith(DietaryAttribute.VEGETARIAN)).isGreaterThanOrEqualTo(8)
        assertThat(datasetRecipes.countWith(DietaryAttribute.VEGAN)).isGreaterThanOrEqualTo(3)
        assertThat(datasetRecipes.countWith(DietaryAttribute.GLUTEN_FREE)).isGreaterThanOrEqualTo(3)
        assertThat(datasetRecipes.countWith(DietaryAttribute.DAIRY_FREE)).isGreaterThanOrEqualTo(3)
        val veganNotVegetarian =
            datasetRecipes.filter {
                DietaryAttribute.VEGAN in it.dietaryAttributes && DietaryAttribute.VEGETARIAN !in it.dietaryAttributes
            }
        assertThat(veganNotVegetarian).isEmpty()
    }

    @Test
    fun `servings 1, 2, 4, 6 and 8 each appear on at least two recipes`() {
        datasetRequiredServings.forEach { servings ->
            assertThat(datasetRecipes.count { it.servings == servings }, "serves $servings").isGreaterThanOrEqualTo(2)
        }
    }

    @Test
    fun `ingredients let include narrow and exclude remove`() {
        assertThat(datasetRecipes.matching(RecipeQuery(includeIngredients = listOf(DATASET_COMMON_INGREDIENT))).size).isGreaterThanOrEqualTo(6)
        assertThat(datasetRecipes.matching(RecipeQuery(includeIngredients = listOf(DATASET_COMMON_INGREDIENT, DATASET_PAIRED_INGREDIENT))).size).isBetween(1, 3)
        val withNuts = datasetRecipes.filter { recipe -> datasetNutIngredients.any { recipe.matches(RecipeQuery(includeIngredients = listOf(it))) } }
        assertThat(withNuts.size).isGreaterThanOrEqualTo(3)
    }

    @Test
    fun `one word is found only through an instruction step`() {
        val found = datasetRecipes.matching(RecipeQuery(text = DATASET_INSTRUCTION_ONLY_WORD))

        assertThat(found).isNotEmpty()
        val alsoInTitleOrDescription =
            found.filter { "${it.title} ${it.description}".contains(DATASET_INSTRUCTION_ONLY_WORD, ignoreCase = true) }
        assertThat(alsoInTitleOrDescription).isEmpty()
    }

    @Test
    fun `accented mixed-case words are searchable in any case`() {
        datasetAccentedWords.forEach { word ->
            assertThat(datasetRecipes.matching(RecipeQuery(text = word.uppercase())), word).isNotEmpty()
        }
    }

    @Test
    fun `has a long title and a long recipe`() {
        assertThat(datasetRecipes.filter { it.title.length >= 40 }).isNotEmpty()
        assertThat(datasetRecipes.filter { it.ingredients.size >= 12 && it.instructions.size >= 8 }).isNotEmpty()
    }

    @Test
    fun `every image URL points to a bundled file`() {
        val missing =
            datasetRecipes
                .mapNotNull { it.imageUrl }
                .filterNot { it.startsWith(ASSET_URL_PREFIX) && File(DATASET_ASSETS_DIR, it.removePrefix(ASSET_URL_PREFIX)).isFile }
        assertThat(missing).isEmpty()
    }

    @Test
    fun `each filter alone returns some recipes but not all`() {
        val queries =
            listOf(
                RecipeQuery(text = DATASET_INSTRUCTION_ONLY_WORD),
                RecipeQuery(vegetarian = true),
                RecipeQuery(vegetarian = false),
                RecipeQuery(minServings = 6),
                RecipeQuery(includeIngredients = listOf(DATASET_COMMON_INGREDIENT)),
                RecipeQuery(excludeIngredients = listOf(datasetNutIngredients.first())),
            )

        queries.forEach { query ->
            assertThat(datasetRecipes.matching(query).size, query.toString()).isBetween(1, datasetRecipes.size - 1)
        }
    }
}

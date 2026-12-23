package com.joaquim.recimechallenge.recipes.presentation.list

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.first
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.presentation.FakeRecipeRepository
import com.joaquim.recimechallenge.saved.FakeSavedRecipeRepository
import com.joaquim.recimechallenge.testdata.AFTER_SUBSCRIPTION_TIMEOUT_MILLIS
import com.joaquim.recimechallenge.testdata.NO_MATCH_TEXT
import com.joaquim.recimechallenge.testdata.WITHIN_DEBOUNCE_MILLIS
import com.joaquim.recimechallenge.testdata.emptyCatalogMessageUi
import com.joaquim.recimechallenge.testdata.filtersLabelUi
import com.joaquim.recimechallenge.testdata.garlic
import com.joaquim.recimechallenge.testdata.lentilSoup
import com.joaquim.recimechallenge.testdata.noConnectionMessageUi
import com.joaquim.recimechallenge.testdata.noMatchingRecipesLabelUi
import com.joaquim.recimechallenge.testdata.noResultsMessageUi
import com.joaquim.recimechallenge.testdata.noSavedRecipesMessageUi
import com.joaquim.recimechallenge.testdata.otherErrorMessages
import com.joaquim.recimechallenge.testdata.padded
import com.joaquim.recimechallenge.testdata.peanuts
import com.joaquim.recimechallenge.testdata.recipeCountSummary
import com.joaquim.recimechallenge.testdata.roastChicken
import com.joaquim.recimechallenge.testdata.savedChip
import com.joaquim.recimechallenge.testdata.serverErrorMessageUi
import com.joaquim.recimechallenge.testdata.servesChip
import com.joaquim.recimechallenge.testdata.shakshuka
import com.joaquim.recimechallenge.testdata.shakshukaCard
import com.joaquim.recimechallenge.testdata.showRecipesLabelUi
import com.joaquim.recimechallenge.testdata.showResultsLabelUi
import com.joaquim.recimechallenge.testdata.testRecipes
import com.joaquim.recimechallenge.testdata.vegetarianChip
import com.joaquim.recimechallenge.testdata.withChip
import com.joaquim.recimechallenge.testdata.withoutChip
import com.joaquim.recimechallenge.testutil.applyEveryFilter
import com.joaquim.recimechallenge.testutil.loadedRecipeListViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeListViewModelTest {
    private val repository = FakeRecipeRepository()
    private val savedRepository = FakeSavedRecipeRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `first load shows loading and then the catalog as cards in order`() = runTest {
        RecipeListViewModel(repository, savedRepository, SavedStateHandle()).state.test {
            assertThat(awaitItem()).isEqualTo(RecipeListState())

            val loaded = awaitItem()
            assertThat(loaded.isLoading).isFalse()
            assertThat(loaded.message).isNull()
            assertThat(loaded.recipes.map { it.id }).isEqualTo(testRecipes.map { it.id })
            assertThat(loaded.recipes).first().isEqualTo(shakshukaCard)
        }
    }

    @Test
    fun `the catalog loads on the first collector and only once across a re-subscription`() = runTest {
        val viewModel = RecipeListViewModel(repository, savedRepository, SavedStateHandle())
        advanceUntilIdle()
        assertThat(repository.searchQueries).isEmpty()

        repeat(2) {
            viewModel.state.test {
                advanceUntilIdle()
                assertThat(expectMostRecentItem().recipes).first().isEqualTo(shakshukaCard)
            }
            advanceTimeBy(AFTER_SUBSCRIPTION_TIMEOUT_MILLIS.milliseconds)
        }

        assertThat(repository.searchQueries).isEqualTo(listOf(RecipeQuery()))
    }

    @Test
    fun `an empty catalog shows the empty message without an action`() = runTest {
        repository.searchResult = Result.Success(emptyList())

        RecipeListViewModel(repository, savedRepository, SavedStateHandle()).state.test {
            skipItems(1)

            assertThat(awaitItem()).isEqualTo(
                RecipeListState(
                    showResultsLabel = noMatchingRecipesLabelUi,
                    isLoading = false,
                    message = emptyCatalogMessageUi,
                ),
            )
        }
    }

    @Test
    fun `a failed load shows the error and retry loads the catalog`() = runTest {
        repository.searchResult = Result.Error(DataError.Network.SERVER_ERROR)
        val viewModel = RecipeListViewModel(repository, savedRepository, SavedStateHandle())

        viewModel.state.test {
            skipItems(1)
            assertThat(awaitItem()).isEqualTo(
                RecipeListState(isLoading = false, message = serverErrorMessageUi),
            )

            repository.searchResult = Result.Success(testRecipes)
            viewModel.onAction(RecipeListAction.OnRetry)

            assertThat(awaitItem()).isEqualTo(RecipeListState())
            assertThat(awaitItem().recipes).first().isEqualTo(shakshukaCard)
        }
    }

    @Test
    fun `no connection shows its own title and body`() = runTest {
        repository.searchResult = Result.Error(DataError.Network.NO_CONNECTION)

        RecipeListViewModel(repository, savedRepository, SavedStateHandle()).state.test {
            skipItems(1)

            assertThat(awaitItem().message).isEqualTo(noConnectionMessageUi)
        }
    }

    @Test
    fun `every other error keeps the load title and gets its own body`() = runTest {
        otherErrorMessages.forEach { (error, message) ->
            repository.searchResult = Result.Error(error)

            RecipeListViewModel(repository, savedRepository, SavedStateHandle()).state.test {
                skipItems(1)

                assertThat(awaitItem().message).isEqualTo(message)
            }
        }
    }

    @Test
    fun `two keystrokes within the debounce make one request with the last text`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository)

        viewModel.onAction(RecipeListAction.OnSearchTextChange(lentilSoup.title.dropLast(1)))
        advanceTimeBy(WITHIN_DEBOUNCE_MILLIS.milliseconds)
        viewModel.onAction(RecipeListAction.OnSearchTextChange(lentilSoup.title))
        advanceTimeBy(WITHIN_DEBOUNCE_MILLIS.milliseconds)
        assertThat(repository.searchQueries).isEqualTo(listOf(RecipeQuery()))

        advanceUntilIdle()
        assertThat(repository.searchQueries).isEqualTo(listOf(RecipeQuery(), RecipeQuery(text = lentilSoup.title)))
    }

    @Test
    fun `a filter change searches at once and shows the refreshing bar over the results`() = runTest {
        val viewModel = RecipeListViewModel(repository, savedRepository, SavedStateHandle())
        val startTime = currentTime

        viewModel.state.test {
            skipItems(2)

            viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
            assertThat(awaitItem().activeFilters).isEqualTo(listOf(vegetarianChip))

            val refreshing = awaitItem()
            assertThat(refreshing.isRefreshing).isTrue()
            assertThat(refreshing.isLoading).isFalse()
            assertThat(refreshing.showResultsLabel).isEqualTo(showRecipesLabelUi)
            assertThat(repository.searchQueries.last()).isEqualTo(RecipeQuery(vegetarian = true))
            assertThat(currentTime).isEqualTo(startTime)
            assertThat(awaitItem().isRefreshing).isFalse()
        }
    }

    @Test
    fun `an added ingredient is trimmed, skips blanks and case duplicates, and clears the draft`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository)

        listOf(garlic.name.padded(), garlic.name.lowercase(), "".padded()).forEach { draft ->
            viewModel.onAction(RecipeListAction.OnIncludeDraftChange(draft))
            viewModel.onAction(RecipeListAction.OnAddInclude)
            runCurrent()

            assertThat(viewModel.state.value.includeDraft).isEmpty()
            assertThat(viewModel.state.value.filters.includeIngredients).isEqualTo(listOf(garlic.name))
        }

        viewModel.onAction(RecipeListAction.OnExcludeDraftChange(peanuts.name.padded()))
        viewModel.onAction(RecipeListAction.OnAddExclude)
        runCurrent()

        assertThat(viewModel.state.value.excludeDraft).isEmpty()
        assertThat(viewModel.state.value.filters.excludeIngredients).isEqualTo(listOf(peanuts.name))
    }

    @Test
    fun `chips, labels and the summary follow the filters and the results`() = runTest {
        val viewModel = RecipeListViewModel(repository, savedRepository, SavedStateHandle())
        assertThat(viewModel.state.value.filtersLabel).isEqualTo(filtersLabelUi)
        assertThat(viewModel.state.value.showResultsLabel).isEqualTo(showRecipesLabelUi)

        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()
        assertThat(viewModel.state.value.showResultsLabel).isEqualTo(showResultsLabelUi(testRecipes.size))
        assertThat(viewModel.state.value.resultSummary).isEqualTo(recipeCountSummary(testRecipes.size))

        val matches = listOf(lentilSoup)
        repository.searchResult = Result.Success(matches)
        viewModel.applyEveryFilter()
        advanceUntilIdle()

        val filtered = viewModel.state.value
        assertThat(filtered.activeFilters).isEqualTo(
            listOf(vegetarianChip, servesChip(roastChicken.servings), withChip(garlic.name), withoutChip(peanuts.name)),
        )
        assertThat(filtered.filtersLabel).isEqualTo(filtersLabelUi(filtered.activeFilters.size))
        assertThat(filtered.showResultsLabel).isEqualTo(showResultsLabelUi(matches.size))
        assertThat(filtered.resultSummary).isEqualTo(recipeCountSummary(matches.size))

        viewModel.onAction(withChip(garlic.name).onRemove)
        viewModel.onAction(withoutChip(peanuts.name).onRemove)
        viewModel.onAction(RecipeListAction.OnVegetarianChange(false))
        runCurrent()

        val remaining = viewModel.state.value
        assertThat(remaining.activeFilters).isEqualTo(listOf(servesChip(roastChicken.servings)))
        assertThat(remaining.filtersLabel).isEqualTo(filtersLabelUi(remaining.activeFilters.size))
        assertThat(remaining.filters).isEqualTo(RecipeQuery(minServings = roastChicken.servings))
    }

    @Test
    fun `clear filters resets the filters and drafts and keeps the text, clear all resets both`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository)
        viewModel.onAction(RecipeListAction.OnSearchTextChange(lentilSoup.title))
        viewModel.applyEveryFilter()
        viewModel.onAction(RecipeListAction.OnIncludeDraftChange(garlic.name))
        viewModel.onAction(RecipeListAction.OnExcludeDraftChange(peanuts.name))
        advanceUntilIdle()
        repository.searchQueries.clear()

        viewModel.onAction(RecipeListAction.OnClearFilters)
        runCurrent()

        assertThat(viewModel.state.value.filters).isEqualTo(RecipeQuery())
        assertThat(viewModel.state.value.activeFilters).isEmpty()
        assertThat(viewModel.state.value.includeDraft).isEmpty()
        assertThat(viewModel.state.value.excludeDraft).isEmpty()
        assertThat(viewModel.state.value.searchText).isEqualTo(lentilSoup.title)
        assertThat(repository.searchQueries).isEqualTo(listOf(RecipeQuery(text = lentilSoup.title)))

        viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
        viewModel.onAction(RecipeListAction.OnIncludeDraftChange(garlic.name))
        viewModel.onAction(RecipeListAction.OnExcludeDraftChange(peanuts.name))
        advanceUntilIdle()
        repository.searchQueries.clear()

        viewModel.onAction(RecipeListAction.OnClearAll)
        runCurrent()

        assertThat(viewModel.state.value.filters).isEqualTo(RecipeQuery())
        assertThat(viewModel.state.value.includeDraft).isEmpty()
        assertThat(viewModel.state.value.excludeDraft).isEmpty()
        assertThat(viewModel.state.value.searchText).isEmpty()
        assertThat(repository.searchQueries).isEqualTo(listOf(RecipeQuery()))
    }

    @Test
    fun `clear search empties the text at once and keeps the filters`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository)
        viewModel.onAction(RecipeListAction.OnSearchTextChange(lentilSoup.title))
        viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
        advanceUntilIdle()
        repository.searchQueries.clear()

        viewModel.onAction(RecipeListAction.OnClearSearch)
        runCurrent()

        assertThat(viewModel.state.value.searchText).isEmpty()
        assertThat(viewModel.state.value.activeFilters).isEqualTo(listOf(vegetarianChip))
        assertThat(repository.searchQueries).isEqualTo(listOf(RecipeQuery(vegetarian = true)))
    }

    @Test
    fun `a newer search cancels the one in flight and only its result reaches the state`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository)
        val gate = CompletableDeferred<Unit>()
        repository.searchGate = gate

        repository.searchResult = Result.Success(listOf(lentilSoup))
        viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
        runCurrent()
        repository.searchResult = Result.Success(listOf(roastChicken))
        viewModel.onAction(RecipeListAction.OnMinServingsChange(roastChicken.servings))
        runCurrent()
        assertThat(repository.searchQueries.last()).isEqualTo(viewModel.state.value.filters)

        viewModel.state.test {
            skipItems(1)
            gate.complete(Unit)

            assertThat(awaitItem().recipes.map { it.id }).isEqualTo(listOf(roastChicken.id))
            expectNoEvents()
        }
    }

    @Test
    fun `a search without matches shows the no-results message with clear filters`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository)
        repository.searchResult = Result.Success(emptyList())

        viewModel.onAction(RecipeListAction.OnSearchTextChange(NO_MATCH_TEXT))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.message).isEqualTo(noResultsMessageUi)
        assertThat(state.showResultsLabel).isEqualTo(noMatchingRecipesLabelUi)
        assertThat(state.resultSummary).isNull()
    }

    @Test
    fun `a failed search clears the previous results and shows the error`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository)
        repository.searchResult = Result.Error(DataError.Network.SERVER_ERROR)

        viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.message).isEqualTo(serverErrorMessageUi)
        assertThat(state.recipes).isEmpty()
        assertThat(state.showResultsLabel).isEqualTo(showRecipesLabelUi)
        assertThat(state.resultSummary).isNull()
        assertThat(state.isRefreshing).isFalse()
    }

    @Test
    fun `a new view model restores the text and filters from saved state and searches with them`() = runTest {
        val savedStateHandle = SavedStateHandle()
        val first = loadedRecipeListViewModel(repository, savedStateHandle)
        first.onAction(RecipeListAction.OnSearchTextChange(lentilSoup.title))
        first.applyEveryFilter()
        first.onAction(RecipeListAction.OnOpenFilters)
        advanceUntilIdle()
        assertThat(first.state.value.isFilterSheetOpen).isTrue()
        val restoredQuery = first.state.value.filters.copy(text = lentilSoup.title)
        repository.searchQueries.clear()

        val restored = loadedRecipeListViewModel(repository, savedStateHandle)

        assertThat(restored.state.value.searchText).isEqualTo(lentilSoup.title)
        assertThat(restored.state.value.filters).isEqualTo(first.state.value.filters)
        assertThat(restored.state.value.activeFilters).isEqualTo(first.state.value.activeFilters)
        assertThat(restored.state.value.isFilterSheetOpen).isFalse()
        assertThat(repository.searchQueries).isEqualTo(listOf(restoredQuery))

        first.onAction(RecipeListAction.OnDismissFilters)
        runCurrent()
        assertThat(first.state.value.isFilterSheetOpen).isFalse()
    }

    @Test
    fun `a recipe click emits an open event for that recipe`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository)

        viewModel.events.test {
            viewModel.onAction(RecipeListAction.OnRecipeClick(lentilSoup.id))

            assertThat(awaitItem()).isEqualTo(RecipeListEvent.OpenRecipe(lentilSoup.id))
        }
    }

    @Test
    fun `the selection marks exactly that card and survives a new search`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository)

        viewModel.onAction(RecipeListAction.OnSelectionChange(lentilSoup.id))
        runCurrent()
        assertThat(viewModel.state.value.recipes.filter { it.isSelected }.map { it.id }).isEqualTo(listOf(lentilSoup.id))

        viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
        advanceUntilIdle()
        assertThat(viewModel.state.value.recipes.filter { it.isSelected }.map { it.id }).isEqualTo(listOf(lentilSoup.id))

        viewModel.onAction(RecipeListAction.OnSelectionChange(null))
        runCurrent()
        assertThat(viewModel.state.value.recipes.filter { it.isSelected }).isEmpty()
    }

    @Test
    fun `saved only shows the saved copies newest first and filters them without a request`() = runTest {
        savedRepository.saved.value = listOf(lentilSoup, roastChicken, shakshuka)
        val viewModel = loadedRecipeListViewModel(repository, savedRepository = savedRepository)
        repository.searchQueries.clear()

        viewModel.onAction(RecipeListAction.OnSavedOnlyChange(true))
        advanceUntilIdle()

        val saved = viewModel.state.value
        assertThat(saved.recipes.map { it.id }).isEqualTo(savedRepository.saved.value.map { it.id })
        assertThat(saved.activeFilters).isEqualTo(listOf(savedChip))
        assertThat(saved.filtersLabel).isEqualTo(filtersLabelUi(saved.activeFilters.size))
        assertThat(saved.resultSummary).isEqualTo(recipeCountSummary(savedRepository.saved.value.size))

        viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
        viewModel.onAction(RecipeListAction.OnIncludeDraftChange(garlic.name.lowercase()))
        viewModel.onAction(RecipeListAction.OnAddInclude)
        advanceUntilIdle()

        assertThat(viewModel.state.value.recipes.map { it.id }).isEqualTo(listOf(lentilSoup.id))
        assertThat(repository.searchQueries).isEmpty()
    }

    @Test
    fun `search text narrows the saved copies without a request`() = runTest {
        savedRepository.saved.value = listOf(lentilSoup, roastChicken, shakshuka)
        val viewModel = loadedRecipeListViewModel(repository, savedRepository = savedRepository)
        viewModel.onAction(RecipeListAction.OnSavedOnlyChange(true))
        advanceUntilIdle()
        repository.searchQueries.clear()

        viewModel.onAction(RecipeListAction.OnSearchTextChange(lentilSoup.title.padded()))
        advanceUntilIdle()

        assertThat(viewModel.state.value.recipes.map { it.id }).isEqualTo(listOf(lentilSoup.id))
        assertThat(repository.searchQueries).isEmpty()
    }

    @Test
    fun `saved only follows the saved copies while it is on`() = runTest {
        savedRepository.saved.value = listOf(roastChicken)
        val viewModel = loadedRecipeListViewModel(repository, savedRepository = savedRepository)
        viewModel.onAction(RecipeListAction.OnSavedOnlyChange(true))
        advanceUntilIdle()

        savedRepository.save(lentilSoup)
        advanceUntilIdle()
        assertThat(viewModel.state.value.recipes.map { it.id }).isEqualTo(listOf(lentilSoup.id, roastChicken.id))

        savedRepository.remove(roastChicken.id)
        advanceUntilIdle()
        assertThat(viewModel.state.value.recipes.map { it.id }).isEqualTo(listOf(lentilSoup.id))
    }

    @Test
    fun `saved only with nothing saved shows the empty-saved message and its action shows the catalog`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository, savedRepository = savedRepository)

        viewModel.onAction(RecipeListAction.OnSavedOnlyChange(true))
        viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
        advanceUntilIdle()

        assertThat(viewModel.state.value.message).isEqualTo(noSavedRecipesMessageUi)
        assertThat(viewModel.state.value.recipes).isEmpty()

        viewModel.onAction(checkNotNull(noSavedRecipesMessageUi.action))
        advanceUntilIdle()

        val catalog = viewModel.state.value
        assertThat(catalog.savedOnly).isFalse()
        assertThat(catalog.message).isNull()
        assertThat(catalog.activeFilters).isEqualTo(listOf(vegetarianChip))
        assertThat(catalog.recipes.map { it.id }).isEqualTo(testRecipes.map { it.id })
    }

    @Test
    fun `saved recipes that match no filter show the no-results message and clearing turns saved only off`() = runTest {
        savedRepository.saved.value = listOf(roastChicken)
        val viewModel = loadedRecipeListViewModel(repository, savedRepository = savedRepository)

        viewModel.onAction(RecipeListAction.OnSavedOnlyChange(true))
        viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
        advanceUntilIdle()
        assertThat(viewModel.state.value.message).isEqualTo(noResultsMessageUi)

        viewModel.onAction(RecipeListAction.OnClearAll)
        advanceUntilIdle()

        assertThat(viewModel.state.value.savedOnly).isFalse()
        assertThat(viewModel.state.value.activeFilters).isEmpty()
        assertThat(viewModel.state.value.recipes.map { it.id }).isEqualTo(testRecipes.map { it.id })
    }

    @Test
    fun `the saved mark follows the saved ids`() = runTest {
        val viewModel = loadedRecipeListViewModel(repository, savedRepository = savedRepository)
        assertThat(viewModel.state.value.recipes.filter { it.isSaved }).isEmpty()

        savedRepository.save(lentilSoup)
        advanceUntilIdle()
        assertThat(viewModel.state.value.recipes.filter { it.isSaved }.map { it.id }).isEqualTo(listOf(lentilSoup.id))

        viewModel.onAction(RecipeListAction.OnVegetarianChange(true))
        advanceUntilIdle()
        assertThat(viewModel.state.value.recipes.filter { it.isSaved }.map { it.id }).isEqualTo(listOf(lentilSoup.id))

        savedRepository.remove(lentilSoup.id)
        advanceUntilIdle()
        assertThat(viewModel.state.value.recipes.filter { it.isSaved }).isEmpty()
    }

    @Test
    fun `a new view model restores saved only and shows the saved copies without a request`() = runTest {
        savedRepository.saved.value = listOf(roastChicken)
        val savedStateHandle = SavedStateHandle()
        val first = loadedRecipeListViewModel(repository, savedStateHandle, savedRepository)
        first.onAction(RecipeListAction.OnSavedOnlyChange(true))
        advanceUntilIdle()
        repository.searchQueries.clear()

        val restored = loadedRecipeListViewModel(repository, savedStateHandle, savedRepository)

        assertThat(restored.state.value.savedOnly).isTrue()
        assertThat(restored.state.value.activeFilters).isEqualTo(listOf(savedChip))
        assertThat(restored.state.value.recipes.map { it.id }).isEqualTo(listOf(roastChicken.id))
        assertThat(repository.searchQueries).isEmpty()
    }
}

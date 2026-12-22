package com.joaquim.recimechallenge.recipes.presentation.list

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.first
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.presentation.FakeRecipeRepository
import com.joaquim.recimechallenge.testdata.emptyCatalogMessageUi
import com.joaquim.recimechallenge.testdata.noConnectionMessageUi
import com.joaquim.recimechallenge.testdata.otherErrorMessages
import com.joaquim.recimechallenge.testdata.serverErrorMessageUi
import com.joaquim.recimechallenge.testdata.shakshukaCard
import com.joaquim.recimechallenge.testdata.testRecipes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeListViewModelTest {
    private val repository = FakeRecipeRepository()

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
        RecipeListViewModel(repository).state.test {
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
        val viewModel = RecipeListViewModel(repository)
        advanceUntilIdle()
        assertThat(repository.searchQueries).isEmpty()

        repeat(2) {
            viewModel.state.test {
                advanceUntilIdle()
                assertThat(expectMostRecentItem().recipes).first().isEqualTo(shakshukaCard)
            }
        }

        assertThat(repository.searchQueries).isEqualTo(listOf(RecipeQuery()))
    }

    @Test
    fun `an empty catalog shows the empty message without an action`() = runTest {
        repository.searchResult = Result.Success(emptyList())

        RecipeListViewModel(repository).state.test {
            skipItems(1)

            assertThat(awaitItem()).isEqualTo(
                RecipeListState(
                    isLoading = false,
                    message = emptyCatalogMessageUi,
                ),
            )
        }
    }

    @Test
    fun `a failed load shows the error and retry loads the catalog`() = runTest {
        repository.searchResult = Result.Error(DataError.Network.SERVER_ERROR)
        val viewModel = RecipeListViewModel(repository)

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

        RecipeListViewModel(repository).state.test {
            skipItems(1)

            assertThat(awaitItem().message).isEqualTo(noConnectionMessageUi)
        }
    }

    @Test
    fun `every other error keeps the load title and gets its own body`() = runTest {
        otherErrorMessages.forEach { (error, message) ->
            repository.searchResult = Result.Error(error)

            RecipeListViewModel(repository).state.test {
                skipItems(1)

                assertThat(awaitItem().message).isEqualTo(message)
            }
        }
    }
}

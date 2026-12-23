package com.joaquim.recimechallenge.recipes.presentation.detail

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.recipes.presentation.FakeRecipeRepository
import com.joaquim.recimechallenge.saved.FakeSavedRecipeRepository
import com.joaquim.recimechallenge.testdata.AFTER_SUBSCRIPTION_TIMEOUT_MILLIS
import com.joaquim.recimechallenge.testdata.UNKNOWN_RECIPE_ID
import com.joaquim.recimechallenge.testdata.recipeNoConnectionMessageUi
import com.joaquim.recimechallenge.testdata.recipeNotFoundMessageUi
import com.joaquim.recimechallenge.testdata.recipeServerErrorMessageUi
import com.joaquim.recimechallenge.testdata.roastChicken
import com.joaquim.recimechallenge.testdata.roastChickenDetail
import com.joaquim.recimechallenge.testdata.savedRecipesErrorText
import com.joaquim.recimechallenge.testdata.savedStorageFullText
import com.joaquim.recimechallenge.testdata.shakshuka
import com.joaquim.recimechallenge.testdata.shakshukaDetail
import com.joaquim.recimechallenge.testutil.collectUntilIdle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeDetailViewModelTest {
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
    fun `the recipe loads on the first collector with its photo description, lines and numbered steps`() = runTest {
        RecipeDetailViewModel(roastChicken.id, repository, savedRepository).state.test {
            assertThat(awaitItem()).isEqualTo(RecipeDetailState())

            assertThat(awaitItem()).isEqualTo(RecipeDetailState(recipe = roastChickenDetail, isLoading = false))
        }
    }

    @Test
    fun `a recipe without a photo has no photo description and every step gets its number`() = runTest {
        RecipeDetailViewModel(shakshuka.id, repository, savedRepository).state.test {
            skipItems(1)

            assertThat(awaitItem().recipe).isEqualTo(shakshukaDetail)
        }
    }

    @Test
    fun `the recipe is requested on the first collector and only once across a re-subscription`() = runTest {
        val viewModel = RecipeDetailViewModel(roastChicken.id, repository, savedRepository)
        advanceUntilIdle()
        assertThat(repository.recipeRequests).isEmpty()

        repeat(2) {
            viewModel.state.test {
                advanceUntilIdle()
                assertThat(expectMostRecentItem().recipe).isEqualTo(roastChickenDetail)
            }
            advanceTimeBy(AFTER_SUBSCRIPTION_TIMEOUT_MILLIS.milliseconds)
        }

        assertThat(repository.recipeRequests).isEqualTo(listOf(roastChicken.id))
    }

    @Test
    fun `a failed load shows the error and retry loads the recipe`() = runTest {
        repository.recipeError = DataError.Network.SERVER_ERROR
        val viewModel = RecipeDetailViewModel(roastChicken.id, repository, savedRepository)

        viewModel.state.test {
            skipItems(1)
            assertThat(awaitItem()).isEqualTo(RecipeDetailState(isLoading = false, message = recipeServerErrorMessageUi))

            repository.recipeError = null
            viewModel.onAction(RecipeDetailAction.OnRetry)

            assertThat(awaitItem()).isEqualTo(RecipeDetailState())
            assertThat(awaitItem().recipe).isEqualTo(roastChickenDetail)
        }
    }

    @Test
    fun `no connection shows its own title and body`() = runTest {
        repository.recipeError = DataError.Network.NO_CONNECTION

        RecipeDetailViewModel(roastChicken.id, repository, savedRepository).state.test {
            skipItems(1)

            assertThat(awaitItem().message).isEqualTo(recipeNoConnectionMessageUi)
        }
    }

    @Test
    fun `an unknown recipe shows the not-found body`() = runTest {
        RecipeDetailViewModel(UNKNOWN_RECIPE_ID, repository, savedRepository).state.test {
            skipItems(1)

            assertThat(awaitItem().message).isEqualTo(recipeNotFoundMessageUi)
        }
    }

    @Test
    fun `back emits a navigate back event`() = runTest {
        val viewModel = RecipeDetailViewModel(roastChicken.id, repository, savedRepository)

        viewModel.events.test {
            viewModel.onAction(RecipeDetailAction.OnBackClick)

            assertThat(awaitItem()).isEqualTo(RecipeDetailEvent.NavigateBack)
        }
    }

    @Test
    fun `the toggle saves the loaded recipe and then removes it, and the state follows the saved ids`() = runTest {
        val viewModel = RecipeDetailViewModel(roastChicken.id, repository, savedRepository)
        collectUntilIdle(viewModel.state)
        assertThat(viewModel.state.value.isSaved).isFalse()

        viewModel.onAction(RecipeDetailAction.OnToggleSave)
        advanceUntilIdle()
        assertThat(savedRepository.saved.value).isEqualTo(listOf(roastChicken))
        assertThat(viewModel.state.value.isSaved).isTrue()

        viewModel.onAction(RecipeDetailAction.OnToggleSave)
        advanceUntilIdle()
        assertThat(savedRepository.saved.value).isEmpty()
        assertThat(viewModel.state.value.isSaved).isFalse()
    }

    @Test
    fun `a recipe saved earlier opens as saved and stays saved across a retry`() = runTest {
        savedRepository.saved.value = listOf(roastChicken)
        val viewModel = RecipeDetailViewModel(roastChicken.id, repository, savedRepository)
        collectUntilIdle(viewModel.state)
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = roastChickenDetail, isLoading = false, isSaved = true))

        viewModel.onAction(RecipeDetailAction.OnRetry)
        advanceUntilIdle()

        assertThat(viewModel.state.value.isSaved).isTrue()
    }

    @Test
    fun `a failed save shows the message and leaves the toggle off`() = runTest {
        savedRepository.error = DataError.Local.UNKNOWN
        val viewModel = RecipeDetailViewModel(roastChicken.id, repository, savedRepository)
        collectUntilIdle(viewModel.state)

        viewModel.events.test {
            viewModel.onAction(RecipeDetailAction.OnToggleSave)

            assertThat(awaitItem()).isEqualTo(RecipeDetailEvent.ShowMessage(savedRecipesErrorText))
        }
        assertThat(viewModel.state.value.isSaved).isFalse()
    }

    @Test
    fun `a save that fails for lack of storage shows the storage message`() = runTest {
        savedRepository.error = DataError.Local.DISK_FULL
        val viewModel = RecipeDetailViewModel(roastChicken.id, repository, savedRepository)
        collectUntilIdle(viewModel.state)

        viewModel.events.test {
            viewModel.onAction(RecipeDetailAction.OnToggleSave)

            assertThat(awaitItem()).isEqualTo(RecipeDetailEvent.ShowMessage(savedStorageFullText))
        }
        assertThat(viewModel.state.value.isSaved).isFalse()
    }

    @Test
    fun `a failed remove shows the message and leaves the toggle on`() = runTest {
        savedRepository.saved.value = listOf(roastChicken)
        savedRepository.error = DataError.Local.UNKNOWN
        val viewModel = RecipeDetailViewModel(roastChicken.id, repository, savedRepository)
        collectUntilIdle(viewModel.state)

        viewModel.events.test {
            viewModel.onAction(RecipeDetailAction.OnToggleSave)

            assertThat(awaitItem()).isEqualTo(RecipeDetailEvent.ShowMessage(savedRecipesErrorText))
        }
        assertThat(viewModel.state.value.isSaved).isTrue()
    }

    @Test
    fun `the toggle does nothing before the recipe has loaded`() = runTest {
        repository.recipeError = DataError.Network.SERVER_ERROR
        val viewModel = RecipeDetailViewModel(roastChicken.id, repository, savedRepository)
        collectUntilIdle(viewModel.state)

        viewModel.onAction(RecipeDetailAction.OnToggleSave)
        advanceUntilIdle()

        assertThat(savedRepository.saved.value).isEmpty()
    }
}

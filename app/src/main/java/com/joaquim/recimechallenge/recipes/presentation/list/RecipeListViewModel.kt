package com.joaquim.recimechallenge.recipes.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.core.presentation.MessageUi
import com.joaquim.recimechallenge.core.presentation.SUBSCRIPTION_TIMEOUT_MILLIS
import com.joaquim.recimechallenge.core.presentation.UiText
import com.joaquim.recimechallenge.core.presentation.toMessageUi
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.domain.RecipeRepository
import com.joaquim.recimechallenge.recipes.presentation.model.toRecipeCardUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecipeListViewModel(
    private val repository: RecipeRepository,
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(RecipeListState())
    val state: StateFlow<RecipeListState> = _state
        .onStart {
            if (!hasLoadedInitialData) {
                load()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MILLIS),
            initialValue = _state.value,
        )

    fun onAction(action: RecipeListAction) {
        when (action) {
            RecipeListAction.OnRetry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, message = null) }
            val result = repository.search(RecipeQuery())
            _state.update {
                when (result) {
                    is Result.Success -> it.copy(
                        recipes = result.data.map(Recipe::toRecipeCardUi),
                        isLoading = false,
                        message = if (result.data.isEmpty()) emptyCatalogMessage else null,
                    )

                    is Result.Error -> it.copy(isLoading = false, message = result.error.toRecipeListMessage())
                }
            }
        }
    }
}

internal val emptyCatalogMessage = MessageUi<RecipeListAction>(
    title = UiText.StringResource(R.string.recipes_empty_title),
    body = UiText.StringResource(R.string.recipes_empty_body),
)

internal fun DataError.toRecipeListMessage(): MessageUi<RecipeListAction> = toMessageUi(
    title = UiText.StringResource(R.string.recipes_error_title),
    retryAction = RecipeListAction.OnRetry,
)

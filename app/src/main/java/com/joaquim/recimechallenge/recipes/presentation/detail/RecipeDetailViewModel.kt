package com.joaquim.recimechallenge.recipes.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.joaquim.recimechallenge.core.presentation.SUBSCRIPTION_TIMEOUT_MILLIS
import com.joaquim.recimechallenge.recipes.domain.RecipeRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecipeDetailViewModel(
    private val recipeId: String,
    private val repository: RecipeRepository,
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _events = Channel<RecipeDetailEvent>()
    val events: Flow<RecipeDetailEvent> = _events.receiveAsFlow()

    private val _state = MutableStateFlow(RecipeDetailState())
    val state: StateFlow<RecipeDetailState> = _state
        .onStart {
            if (!hasLoadedInitialData) {
                loadRecipe()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MILLIS),
            initialValue = _state.value,
        )

    fun onAction(action: RecipeDetailAction) {
        when (action) {
            RecipeDetailAction.OnRetry -> {
                _state.update { RecipeDetailState() }
                loadRecipe()
            }

            RecipeDetailAction.OnBackClick -> viewModelScope.launch { _events.send(RecipeDetailEvent.NavigateBack) }
        }
    }

    private fun loadRecipe() {
        viewModelScope.launch {
            val result = repository.getRecipe(recipeId)
            _state.update { result.toRecipeDetailState() }
        }
    }
}

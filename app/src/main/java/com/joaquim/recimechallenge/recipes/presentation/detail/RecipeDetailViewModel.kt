package com.joaquim.recimechallenge.recipes.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.core.presentation.SUBSCRIPTION_TIMEOUT_MILLIS
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.recipes.domain.RecipeRepository
import com.joaquim.recimechallenge.saved.domain.SavedRecipeRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecipeDetailViewModel(
    private val recipeId: String,
    private val repository: RecipeRepository,
    private val savedRepository: SavedRecipeRepository,
) : ViewModel() {

    private var hasLoadedInitialData = false

    private var loadedRecipe: Recipe? = null

    private val _events = Channel<RecipeDetailEvent>()
    val events: Flow<RecipeDetailEvent> = _events.receiveAsFlow()

    private val _state = MutableStateFlow(RecipeDetailState())
    val state: StateFlow<RecipeDetailState> = _state
        .combine(savedRepository.observeSavedIds()) { state, savedIds -> state.copy(isSaved = recipeId in savedIds) }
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

            RecipeDetailAction.OnToggleSave -> toggleSave()
        }
    }

    private fun loadRecipe() {
        viewModelScope.launch {
            val result = repository.getRecipe(recipeId)
            if (result is Result.Success) loadedRecipe = result.data
            _state.update { result.toRecipeDetailState() }
        }
    }

    private fun toggleSave() {
        val recipe = loadedRecipe ?: return
        viewModelScope.launch {
            val result = if (state.value.isSaved) savedRepository.remove(recipe.id) else savedRepository.save(recipe)
            if (result is Result.Error) _events.send(RecipeDetailEvent.ShowMessage(result.error.toSavedUpdateFailedMessage()))
        }
    }
}

package com.joaquim.recimechallenge.recipes.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.joaquim.recimechallenge.core.data.AppJson
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.core.presentation.SUBSCRIPTION_TIMEOUT_MILLIS
import com.joaquim.recimechallenge.recipes.domain.RecipeQuery
import com.joaquim.recimechallenge.recipes.domain.RecipeRepository
import com.joaquim.recimechallenge.recipes.domain.normalizedTerms
import com.joaquim.recimechallenge.saved.domain.SavedRecipeRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

private const val QUERY_KEY = "query"
private const val SAVED_ONLY_KEY = "savedOnly"
private const val SEARCH_DEBOUNCE_MILLIS = 300L
private const val NO_DEBOUNCE_MILLIS = 0L

class RecipeListViewModel(
    private val repository: RecipeRepository,
    private val savedRepository: SavedRecipeRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val retries = MutableStateFlow(0)

    private val _events = Channel<RecipeListEvent>()
    val events: Flow<RecipeListEvent> = _events.receiveAsFlow()

    private val _state = MutableStateFlow(restoredState())
    private var searchedText = _state.value.searchText.trim()
    val state: StateFlow<RecipeListState> = _state
        .combine(savedRepository.observeSavedIds()) { state, savedIds -> state.withSavedIds(savedIds) }
        .onStart {
            if (!hasLoadedInitialData) {
                observeQuery()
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
            is RecipeListAction.OnSearchTextChange -> updateQuery { it.copy(searchText = action.text) }

            RecipeListAction.OnClearSearch -> updateQuery { it.copy(searchText = "") }

            RecipeListAction.OnOpenFilters -> _state.update { it.copy(isFilterSheetOpen = true) }

            RecipeListAction.OnDismissFilters -> _state.update { it.copy(isFilterSheetOpen = false) }

            is RecipeListAction.OnVegetarianChange -> updateFilters { it.copy(vegetarian = if (action.enabled) true else null) }

            is RecipeListAction.OnMinServingsChange -> updateFilters { it.copy(minServings = action.servings) }

            is RecipeListAction.OnIncludeDraftChange -> _state.update { it.copy(includeDraft = action.text) }

            RecipeListAction.OnAddInclude -> updateQuery {
                it
                    .withFilters(it.filters.copy(includeIngredients = (it.filters.includeIngredients + it.includeDraft).normalizedTerms()))
                    .copy(includeDraft = "")
            }

            is RecipeListAction.OnRemoveInclude -> updateFilters { it.copy(includeIngredients = it.includeIngredients - action.term) }

            is RecipeListAction.OnExcludeDraftChange -> _state.update { it.copy(excludeDraft = action.text) }

            RecipeListAction.OnAddExclude -> updateQuery {
                it
                    .withFilters(it.filters.copy(excludeIngredients = (it.filters.excludeIngredients + it.excludeDraft).normalizedTerms()))
                    .copy(excludeDraft = "")
            }

            is RecipeListAction.OnRemoveExclude -> updateFilters { it.copy(excludeIngredients = it.excludeIngredients - action.term) }

            is RecipeListAction.OnSavedOnlyChange -> updateQuery { it.withFilters(it.filters, savedOnly = action.enabled) }

            RecipeListAction.OnClearFilters -> updateQuery {
                it.withFilters(RecipeQuery(), savedOnly = false).copy(includeDraft = "", excludeDraft = "")
            }

            RecipeListAction.OnClearAll -> updateQuery {
                it.withFilters(RecipeQuery(), savedOnly = false).copy(searchText = "", includeDraft = "", excludeDraft = "")
            }

            RecipeListAction.OnRetry -> {
                _state.update { it.copy(isLoading = true, message = null) }
                retries.update { it + 1 }
            }

            is RecipeListAction.OnRecipeClick -> viewModelScope.launch { _events.send(RecipeListEvent.OpenRecipe(action.id)) }

            is RecipeListAction.OnSelectionChange -> _state.update { it.withSelection(action.id) }
        }
    }

    private fun restoredState(): RecipeListState {
        val query = savedStateHandle.get<String>(QUERY_KEY)?.let { AppJson.decodeFromString<RecipeQuery>(it) } ?: RecipeQuery()
        return RecipeListState(searchText = query.text)
            .withFilters(query.copy(text = ""), savedOnly = savedStateHandle[SAVED_ONLY_KEY] ?: false)
    }

    private fun updateFilters(change: (RecipeQuery) -> RecipeQuery) {
        updateQuery { it.withFilters(change(it.filters)) }
    }

    private fun updateQuery(change: (RecipeListState) -> RecipeListState) {
        val updated = _state.updateAndGet(change)
        savedStateHandle[QUERY_KEY] = AppJson.encodeToString(updated.filters.copy(text = updated.searchText))
        savedStateHandle[SAVED_ONLY_KEY] = updated.savedOnly
    }

    @OptIn(FlowPreview::class)
    private fun observeQuery() {
        viewModelScope.launch {
            _state
                .map { it.filters.copy(text = it.searchText.trim()) to it.savedOnly }
                .distinctUntilChanged()
                .debounce { (query, _) -> if (query.text.isEmpty() || query.text == searchedText) NO_DEBOUNCE_MILLIS else SEARCH_DEBOUNCE_MILLIS }
                .distinctUntilChanged()
                .combine(retries) { request, _ -> request }
                .collectLatest { (query, savedOnly) -> if (savedOnly) showSaved(query) else search(query) }
        }
    }

    private suspend fun showSaved(query: RecipeQuery) {
        searchedText = query.text
        savedRepository.observeSaved().collect { saved -> _state.update { it.withSavedResults(saved, query) } }
    }

    private suspend fun search(query: RecipeQuery) {
        searchedText = query.text
        _state.update { it.copy(isRefreshing = !it.isLoading, showResultsLabel = showRecipesLabel) }
        val result = repository.search(query)
        _state.update {
            when (result) {
                is Result.Success -> it.withResults(result.data, query)

                is Result.Error -> it.copy(
                    recipes = emptyList(),
                    resultSummary = null,
                    showResultsLabel = showRecipesLabel,
                    isLoading = false,
                    isRefreshing = false,
                    message = result.error.toRecipeListMessage(),
                )
            }
        }
    }
}

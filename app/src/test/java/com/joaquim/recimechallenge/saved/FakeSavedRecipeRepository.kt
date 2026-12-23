package com.joaquim.recimechallenge.saved

import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.EmptyResult
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.saved.domain.SavedRecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeSavedRecipeRepository : SavedRecipeRepository {
    val saved = MutableStateFlow(emptyList<Recipe>())

    var error: DataError.Local? = null

    override fun observeSaved(): Flow<List<Recipe>> = saved

    override fun observeSavedIds(): Flow<Set<String>> = saved.map { recipes -> recipes.map { it.id }.toSet() }

    override suspend fun save(recipe: Recipe): EmptyResult<DataError.Local> = update { saved -> listOf(recipe) + saved.filterNot { it.id == recipe.id } }

    override suspend fun remove(id: String): EmptyResult<DataError.Local> = update { saved -> saved.filterNot { it.id == id } }

    private fun update(change: (List<Recipe>) -> List<Recipe>): EmptyResult<DataError.Local> {
        error?.let { return Result.Error(it) }
        saved.update(change)
        return Result.Success(Unit)
    }
}

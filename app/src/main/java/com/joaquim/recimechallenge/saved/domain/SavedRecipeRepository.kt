package com.joaquim.recimechallenge.saved.domain

import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.EmptyResult
import com.joaquim.recimechallenge.recipes.domain.Recipe
import kotlinx.coroutines.flow.Flow

interface SavedRecipeRepository {
    fun observeSaved(): Flow<List<Recipe>>

    fun observeSavedIds(): Flow<Set<String>>

    suspend fun save(recipe: Recipe): EmptyResult<DataError.Local>

    suspend fun remove(id: String): EmptyResult<DataError.Local>
}

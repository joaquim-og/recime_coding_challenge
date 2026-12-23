package com.joaquim.recimechallenge.saved.data

import com.joaquim.recimechallenge.core.data.safeLocalCall
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.EmptyResult
import com.joaquim.recimechallenge.recipes.domain.Recipe
import com.joaquim.recimechallenge.saved.domain.SavedRecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class RoomSavedRecipeRepository(
    private val dao: SavedRecipeDao,
    private val clock: Clock = Clock.System,
) : SavedRecipeRepository {
    override fun observeSaved(): Flow<List<Recipe>> = dao.observeAll().map { entities -> entities.mapNotNull { it.toRecipeOrNull() } }

    override fun observeSavedIds(): Flow<Set<String>> = dao.observeIds().map { it.toSet() }

    override suspend fun save(recipe: Recipe): EmptyResult<DataError.Local> = safeLocalCall {
        dao.upsert(recipe.toSavedRecipeEntity(clock.now().toEpochMilliseconds()))
    }

    override suspend fun remove(id: String): EmptyResult<DataError.Local> = safeLocalCall { dao.deleteById(id) }
}

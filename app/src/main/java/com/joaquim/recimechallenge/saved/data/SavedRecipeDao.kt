package com.joaquim.recimechallenge.saved.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedRecipeDao {
    @Query("SELECT * FROM $SAVED_RECIPES_TABLE ORDER BY $SAVED_AT_COLUMN DESC")
    fun observeAll(): Flow<List<SavedRecipeEntity>>

    @Query("SELECT $ID_COLUMN FROM $SAVED_RECIPES_TABLE")
    fun observeIds(): Flow<List<String>>

    @Upsert
    suspend fun upsert(entity: SavedRecipeEntity)

    @Query("DELETE FROM $SAVED_RECIPES_TABLE WHERE $ID_COLUMN = :id")
    suspend fun deleteById(id: String)
}

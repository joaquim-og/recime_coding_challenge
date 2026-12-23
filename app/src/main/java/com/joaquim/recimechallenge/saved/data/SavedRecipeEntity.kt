package com.joaquim.recimechallenge.saved.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

internal const val SAVED_RECIPES_TABLE = "saved_recipes"
internal const val ID_COLUMN = "id"
internal const val SAVED_AT_COLUMN = "saved_at_millis"
private const val RECIPE_JSON_COLUMN = "recipe_json"

@Entity(tableName = SAVED_RECIPES_TABLE)
data class SavedRecipeEntity(
    @PrimaryKey
    @ColumnInfo(name = ID_COLUMN)
    val id: String,
    @ColumnInfo(name = SAVED_AT_COLUMN)
    val savedAtMillis: Long,
    @ColumnInfo(name = RECIPE_JSON_COLUMN)
    val recipeJson: String,
)

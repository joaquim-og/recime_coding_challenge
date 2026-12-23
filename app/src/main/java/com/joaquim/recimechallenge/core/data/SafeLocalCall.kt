package com.joaquim.recimechallenge.core.data

import android.database.sqlite.SQLiteFullException
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.EmptyResult
import com.joaquim.recimechallenge.core.domain.Result
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal suspend inline fun safeLocalCall(execute: () -> Unit): EmptyResult<DataError.Local> = try {
    execute()
    Result.Success(Unit)
} catch (e: SQLiteFullException) {
    currentCoroutineContext().ensureActive()
    Result.Error(DataError.Local.DISK_FULL)
} catch (e: Exception) {
    currentCoroutineContext().ensureActive()
    Result.Error(DataError.Local.UNKNOWN)
}

package com.joaquim.recimechallenge.core.data

import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.io.IOException

private const val LAST_SERVER_ERROR_CODE = 599
private val SERVER_ERRORS = HttpStatusCode.InternalServerError.value..LAST_SERVER_ERROR_CODE

internal suspend inline fun <reified T> safeCall(execute: () -> HttpResponse): Result<T, DataError.Network> = try {
    responseToResult(execute())
} catch (e: IOException) {
    Result.Error(DataError.Network.NO_CONNECTION)
} catch (e: ContentConvertException) {
    Result.Error(DataError.Network.SERIALIZATION)
} catch (e: Exception) {
    currentCoroutineContext().ensureActive()
    Result.Error(DataError.Network.UNKNOWN)
}

internal suspend inline fun <reified T> responseToResult(response: HttpResponse): Result<T, DataError.Network> = if (response.status.isSuccess()) {
    Result.Success(response.body<T>())
} else {
    Result.Error(response.status.toNetworkError())
}

internal fun HttpStatusCode.toNetworkError(): DataError.Network = when {
    this == HttpStatusCode.BadRequest -> DataError.Network.BAD_REQUEST
    this == HttpStatusCode.NotFound -> DataError.Network.NOT_FOUND
    value in SERVER_ERRORS -> DataError.Network.SERVER_ERROR
    else -> DataError.Network.UNKNOWN
}

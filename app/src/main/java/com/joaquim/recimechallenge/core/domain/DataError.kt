package com.joaquim.recimechallenge.core.domain

sealed interface DataError : Error {
    enum class Network : DataError {
        NO_CONNECTION,
        BAD_REQUEST,
        NOT_FOUND,
        SERVER_ERROR,
        SERIALIZATION,
        UNKNOWN,
    }
}

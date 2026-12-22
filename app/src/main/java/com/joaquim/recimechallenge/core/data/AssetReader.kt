package com.joaquim.recimechallenge.core.data

fun interface AssetReader {
    fun read(path: String): String
}

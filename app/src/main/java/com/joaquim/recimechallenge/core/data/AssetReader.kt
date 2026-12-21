package com.joaquim.recimechallenge.core.data

import android.content.Context

fun interface AssetReader {
    fun read(path: String): String
}

class AndroidAssetReader(
    private val context: Context,
) : AssetReader {
    override fun read(path: String): String = context.assets
        .open(path)
        .bufferedReader()
        .use { it.readText() }
}

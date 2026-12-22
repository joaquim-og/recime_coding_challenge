package com.joaquim.recimechallenge.core.data

import android.content.Context

class AndroidAssetReader(
    private val context: Context,
) : AssetReader {
    override fun read(path: String): String = context.assets
        .open(path)
        .bufferedReader()
        .use { it.readText() }
}

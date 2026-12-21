package com.joaquim.recimechallenge.core.data.di

import com.joaquim.recimechallenge.core.data.AndroidAssetReader
import com.joaquim.recimechallenge.core.data.AssetReader
import com.joaquim.recimechallenge.core.data.buildHttpClient
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule =
    module {
        singleOf(::AndroidAssetReader) { bind<AssetReader>() }
        single { buildHttpClient(get()) }
    }

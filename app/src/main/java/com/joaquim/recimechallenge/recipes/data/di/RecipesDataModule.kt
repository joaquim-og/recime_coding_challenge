package com.joaquim.recimechallenge.recipes.data.di

import com.joaquim.recimechallenge.recipes.data.KtorRecipeRepository
import com.joaquim.recimechallenge.recipes.data.mock.buildMockRecipeEngine
import com.joaquim.recimechallenge.recipes.domain.RecipeRepository
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val recipesDataModule =
    module {
        single<HttpClientEngine> { buildMockRecipeEngine(get()) }
        singleOf(::KtorRecipeRepository) { bind<RecipeRepository>() }
    }

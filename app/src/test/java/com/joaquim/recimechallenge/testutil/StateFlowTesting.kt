package com.joaquim.recimechallenge.testutil

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle

@OptIn(ExperimentalCoroutinesApi::class)
fun <T> TestScope.collectUntilIdle(state: StateFlow<T>) {
    backgroundScope.launch { state.collect {} }
    advanceUntilIdle()
}

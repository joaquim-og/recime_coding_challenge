package com.joaquim.recimechallenge.testutil

import kotlin.time.Clock
import kotlin.time.Instant

class TickingClock : Clock {
    private var millis = 0L

    override fun now(): Instant = Instant.fromEpochMilliseconds(++millis)
}

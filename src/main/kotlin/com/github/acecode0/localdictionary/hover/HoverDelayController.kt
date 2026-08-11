package com.github.acecode0.localdictionary.hover

interface HoverScheduler {
    fun cancelAll()

    fun schedule(delayMillis: Int, action: () -> Unit)
}

class HoverDelayController(private val scheduler: HoverScheduler) {
    fun schedule(action: () -> Unit) {
        cancel()
        scheduler.schedule(HOVER_DELAY_MILLIS, action)
    }

    fun cancel() {
        scheduler.cancelAll()
    }

    private companion object {
        const val HOVER_DELAY_MILLIS = 250
    }
}

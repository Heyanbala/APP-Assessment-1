package com.example.example.data.model

data class WorkerTimerState(
    val accumulatedSeconds: Long,
    val startedAtMillis: Long?,
    val running: Boolean
) {
    fun elapsedSeconds(nowMillis: Long = System.currentTimeMillis()): Long {
        return if (running && startedAtMillis != null) {
            accumulatedSeconds + ((nowMillis - startedAtMillis) / 1000)
        } else {
            accumulatedSeconds
        }
    }
}

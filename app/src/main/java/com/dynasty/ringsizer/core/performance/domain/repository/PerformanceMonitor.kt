package com.dynasty.ringsizer.core.performance.domain.repository

interface PerformanceMonitor {
    fun startTrace(name: String): TraceHandle
}

interface TraceHandle {
    fun putAttribute(name: String, value: String)
    fun putMetric(name: String, value: Long)
    fun incrementMetric(name: String, incrementBy: Long = 1L)
    fun stop()
}

/**
 * Runs [block] inside a trace with the given [name] and [attributes].
 *
 * The trace is always stopped, even if [block] throws. Prefer this over
 * manual `startTrace`/`stop` unless the trace needs to span multiple
 * operations (e.g. two screens).
 */
inline fun <T> PerformanceMonitor.trace(
    name: String,
    attributes: Map<String, String> = emptyMap(),
    block: () -> T
): T {
    val handle = startTrace(name)
    attributes.forEach { (key, value) -> handle.putAttribute(key, value) }
    return try {
        block()
    } finally {
        handle.stop()
    }
}
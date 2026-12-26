package com.dynasty.ringsizer.core.performance.data.repository

import com.dynasty.ringsizer.core.performance.domain.repository.PerformanceMonitor
import com.dynasty.ringsizer.core.performance.domain.repository.TraceHandle
import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.perf.metrics.Trace
import timber.log.Timber

class FirebasePerformanceMonitorImpl : PerformanceMonitor {

    private val firebasePerformance: FirebasePerformance = FirebasePerformance.getInstance()

    override fun startTrace(name: String): TraceHandle {
        val trace = firebasePerformance.newTrace(name).apply { start() }
        Timber.tag("Performance").d("trace_started=%s", name)
        return FirebaseTraceHandle(name, trace)
    }
}

private class FirebaseTraceHandle(
    private val name: String,
    private val trace: Trace
) : TraceHandle {

    override fun putAttribute(name: String, value: String) {
        trace.putAttribute(name, value.take(100))
    }

    override fun putMetric(name: String, value: Long) {
        trace.putMetric(name, value)
    }

    override fun incrementMetric(name: String, incrementBy: Long) {
        trace.incrementMetric(name, incrementBy)
    }

    override fun stop() {
        trace.stop()
        Timber.tag("Performance").d("trace_stopped=%s", name)
    }
}
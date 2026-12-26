package com.dynasty.ringsizer.core.analytics.data.repository

import com.dynasty.ringsizer.core.analytics.data.provider.AnalyticsProvider
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsUserProperty
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics

class AnalyticsImpl(
    private val providers: List<AnalyticsProvider>
) : Analytics {

    override fun logEvent(event: AnalyticsEvent) {
        providers.forEach { it.logEvent(event) }
    }

    override fun setUserProperty(property: AnalyticsUserProperty, value: String) {
        providers.forEach { it.setUserProperty(property, value) }
    }
}
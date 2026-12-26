package com.dynasty.ringsizer.core.analytics.data.provider

import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsUserProperty

interface AnalyticsProvider {
    fun logEvent(event: AnalyticsEvent)
    fun setUserProperty(property: AnalyticsUserProperty, value: String)
}
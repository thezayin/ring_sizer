package com.dynasty.ringsizer.core.analytics.domain.repository

import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsUserProperty

interface Analytics {
    fun logEvent(event: AnalyticsEvent)
    fun setUserProperty(property: AnalyticsUserProperty, value: String)
}
package com.dynasty.ringsizer.core.analytics.data.provider

import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsUserProperty
import timber.log.Timber

class TimberAnalyticsProvider : AnalyticsProvider {

    override fun logEvent(event: AnalyticsEvent) {
        Timber.tag("Analytics").d("event=%s params=%s", event.name, event.params)
    }

    override fun setUserProperty(property: AnalyticsUserProperty, value: String) {
        Timber.tag("Analytics").d("user_property=%s value=%s", property.key, value)
    }
}
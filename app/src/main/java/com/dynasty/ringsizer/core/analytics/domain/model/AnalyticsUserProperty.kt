package com.dynasty.ringsizer.core.analytics.domain.model

enum class AnalyticsUserProperty(val key: String) {
    CALIBRATION_STATUS("calibration_status"), DEFAULT_SIZE_SYSTEM("default_size_system"), MEASUREMENT_UNIT(
        "measurement_unit"
    ),
    THEME_MODE("theme_mode"), SAVED_SIZE_BUCKET("saved_size_bucket")
}
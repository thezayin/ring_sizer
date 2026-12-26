package com.dynasty.ringsizer.features.home.domain.model

import com.dynasty.ringsizer.core.common.sizing.SizeSystem

data class HomeSnapshot(
    val isCalibrated: Boolean = false,
    val defaultSizeSystem: SizeSystem = SizeSystem.US,
    val savedSizeId: String? = null,
    val sizeDisplayLabel: String? = null,
    val personName: String? = null,
    val isMe: Boolean = false,
    val isSizeCalibrated: Boolean = false,
    val accuracyValueMm: Double? = null,
    val skipPaperStripSteps: Boolean = false
) {
    val hasSavedSize: Boolean
        get() = savedSizeId != null && sizeDisplayLabel != null
}
package com.dynasty.ringsizer.core.datastore.domain.model

import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem

data class AppSettings(
    val welcomeSeen: Boolean = false,
    val defaultSizeSystem: SizeSystem = SizeSystem.US,
    val units: MeasurementUnit = MeasurementUnit.MM,
    val hapticsEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val lastResultTab: SizeSystem = SizeSystem.US,
    val skipPaperStripSteps: Boolean = false,
    val lastCircleDiameterMm: Double = RingSizingMath.DEFAULT_DIAMETER_MM
)
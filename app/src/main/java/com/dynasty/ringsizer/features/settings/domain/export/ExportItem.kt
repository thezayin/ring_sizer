package com.dynasty.ringsizer.features.settings.domain.export

data class ExportItem(
    val name: String,
    val personName: String,
    val handLabel: String,
    val fingerLabel: String,
    val diameterMm: Double,
    val circumferenceMm: Double,
    val usLabel: String,
    val ukLabel: String,
    val euLabel: String,
    val jpLabel: String,
    val methodLabel: String,
    val bandWidthLabel: String,
    val isCalibrated: Boolean,
    val accuracyMm: Double,
    val dateMillis: Long,
    val note: String
)
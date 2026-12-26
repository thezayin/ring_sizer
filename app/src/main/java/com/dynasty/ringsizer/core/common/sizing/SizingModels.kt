package com.dynasty.ringsizer.core.common.sizing

import androidx.annotation.StringRes
import com.dynasty.ringsizer.R

enum class SizeSystem(
    @StringRes val labelRes: Int,
    @StringRes val fullNameRes: Int
) {
    US(R.string.size_system_us, R.string.size_system_us_full),
    UK(R.string.size_system_uk, R.string.size_system_uk_full),
    EU(R.string.size_system_eu, R.string.size_system_eu_full),
    JP(R.string.size_system_jp, R.string.size_system_jp_full)
}

enum class BandWidth(
    @StringRes val labelRes: Int,
    val quarterStepsUp: Int
) {
    NARROW(R.string.band_width_narrow, 0),
    MEDIUM(R.string.band_width_medium, 1),
    WIDE(R.string.band_width_wide, 2)
}

enum class MeasurementUnit(@StringRes val labelRes: Int) {
    MM(R.string.unit_mm),
    IN(R.string.unit_in)
}

enum class MeasureMethod(@StringRes val labelRes: Int) {
    MATCH_RING(R.string.method_match_ring),
    PAPER_STRIP(R.string.method_paper_strip)
}

enum class Hand(@StringRes val labelRes: Int) {
    RIGHT(R.string.hand_right),
    LEFT(R.string.hand_left)
}

enum class Finger(@StringRes val labelRes: Int) {
    THUMB(R.string.finger_thumb),
    INDEX(R.string.finger_index),
    MIDDLE(R.string.finger_middle),
    RING(R.string.finger_ring),
    LITTLE(R.string.finger_little)
}

enum class CalibrationReference(
    @StringRes val labelRes: Int,
    val widthMm: Double
) {
    PAYMENT_CARD(R.string.ref_payment_card, 85.60),
    US_QUARTER(R.string.ref_us_quarter, 24.26),
    EURO_1(R.string.ref_euro_1, 23.25),
    UK_1_POUND(R.string.ref_uk_1_pound, 23.43),
    AUD_1(R.string.ref_aud_1, 25.00),
    CAD_1(R.string.ref_cad_1, 26.50),
    KNOWN_OBJECT(R.string.ref_known_object, 0.0)
}

data class RingSizeConversion(
    val diameterMm: Double,
    val circumferenceMm: Double,
    val usSize: Double,
    val usLabel: String,
    val ukLabel: String,
    val euSize: Double,
    val euLabel: String,
    val jpLabel: String,
    val isOutOfRange: Boolean
)
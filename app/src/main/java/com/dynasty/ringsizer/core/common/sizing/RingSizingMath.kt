package com.dynasty.ringsizer.core.common.sizing

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.round

object RingSizingMath {

    /**
     * Default starting diameter (17.3 mm ≈ US 7) — used as the initial value
     * for "Match a ring" on first launch and as a fallback wherever a
     * diameter default is needed. Not a bound and not configurable by
     * Remote Config — it's a UX default.
     */
    const val DEFAULT_DIAMETER_MM = 17.3

    /** Paper strip length in mm → inside diameter in mm (length ÷ π). */
    fun stripLengthToDiameterMm(stripLengthMm: Double): Double = stripLengthMm / PI

    /** Diameter in mm → inside circumference in mm (diameter × π). */
    fun diameterToCircumferenceMm(diameterMm: Double): Double = diameterMm * PI

    /** Diameter in mm → raw US size (unrounded). */
    fun diameterToUsRaw(diameterMm: Double): Double = (diameterMm - 11.63) / 0.8128

    /** US size → inside diameter in mm (reverse of [diameterToUsRaw]). */
    fun usToDiameterMm(usSize: Double): Double = usSize * 0.8128 + 11.63

    /** Rounds to the nearest quarter size. */
    fun roundToQuarter(value: Double): Double = round(value * 4.0) / 4.0

    fun isOutOfRange(
        diameterMm: Double,
        config: SizingConfig = SizingConfig.DEFAULT
    ): Boolean = diameterMm < config.usualMinDiameterMm ||
            diameterMm > config.usualMaxDiameterMm

    fun convertFromDiameter(
        diameterMm: Double,
        config: SizingConfig = SizingConfig.DEFAULT
    ): RingSizeConversion {
        val circumferenceMm = diameterToCircumferenceMm(diameterMm)
        val usRounded = roundToQuarter(diameterToUsRaw(diameterMm))
        val euRounded = roundToQuarter(circumferenceMm)

        return RingSizeConversion(
            diameterMm = diameterMm,
            circumferenceMm = circumferenceMm,
            usSize = usRounded,
            usLabel = formatFraction(usRounded),
            ukLabel = RingSizeTable.ukLabelFor(usRounded),
            euSize = euRounded,
            euLabel = formatFraction(euRounded),
            jpLabel = RingSizeTable.jpLabelFor(usRounded),
            isOutOfRange = isOutOfRange(diameterMm, config)
        )
    }

    fun convertFromUs(
        usSize: Double,
        config: SizingConfig = SizingConfig.DEFAULT
    ): RingSizeConversion = convertFromDiameter(usToDiameterMm(usSize), config)

    fun likelyUsRange(
        diameterMm: Double,
        isCalibrated: Boolean,
        config: SizingConfig = SizingConfig.DEFAULT
    ): Pair<String, String> {
        val errorMm = if (isCalibrated) config.calibratedErrorMm else config.estimatedErrorMm
        val lowUs = roundToQuarter(diameterToUsRaw(diameterMm - errorMm))
        val highUs = roundToQuarter(diameterToUsRaw(diameterMm + errorMm))
        return formatFraction(lowUs) to formatFraction(highUs)
    }

    fun suggestedUsForBandWidth(baseUsSize: Double, bandWidth: BandWidth): String {
        val adjusted = baseUsSize + (bandWidth.quarterStepsUp * 0.25)
        return formatFraction(roundToQuarter(adjusted))
    }

    fun formatFraction(value: Double): String {
        val sign = if (value < 0.0) "-" else ""
        val magnitude = abs(value)
        val whole = floor(magnitude).toInt()
        val frac = magnitude - whole
        val body = when {
            frac < 0.125 -> "$whole"
            frac < 0.375 -> "${whole}¼"
            frac < 0.625 -> "${whole}½"
            frac < 0.875 -> "${whole}¾"
            else -> "${whole + 1}"
        }
        return if (body == "0") "0" else "$sign$body"
    }
}
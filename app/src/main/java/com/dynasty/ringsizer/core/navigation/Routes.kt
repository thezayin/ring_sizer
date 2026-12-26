package com.dynasty.ringsizer.core.navigation

import com.dynasty.ringsizer.core.common.export.InlineResultData
import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.CalibrationReference
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import kotlinx.serialization.Serializable

enum class CalibrationSource {
    ONBOARDING, HOME, SETTINGS, RECALIBRATE;

    companion object {
        fun fromName(value: String?): CalibrationSource =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: ONBOARDING
    }
}

sealed interface Route {
    @Serializable
    data object Welcome : Route

    @Serializable
    data class Calibration(val source: CalibrationSource = CalibrationSource.ONBOARDING) : Route

    @Serializable
    data class CalibrationDone(
        val reference: CalibrationReference,
        val source: CalibrationSource,
        val pxPerMm: Double
    ) : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object MatchRing : Route

    @Serializable
    data object PaperStripSteps : Route

    @Serializable
    data object PaperStripMeasure : Route

    @Serializable
    data class Result(
        val diameterMm: Double,
        val isCalibrated: Boolean,
        val method: MeasureMethod
    ) : Route

    @Serializable
    data object SavedSizes : Route

    @Serializable
    data class SizeDetail(val sizeId: String) : Route

    @Serializable
    data object People : Route

    @Serializable
    data class ProfileEdit(val personId: String? = null) : Route

    @Serializable
    data object GiftMode : Route

    @Serializable
    data object GuideAndTools : Route

    @Serializable
    data class GuideArticle(val articleId: String) : Route

    @Serializable
    data object Converter : Route

    @Serializable
    data object WidthGuide : Route

    @Serializable
    data class Export(
        val sizeIds: List<String> = emptyList(),
        val inlineDiameterMm: Double? = null,
        val inlineIsCalibrated: Boolean? = null,
        val inlineMethod: MeasureMethod? = null,
        val inlineAccuracyMm: Double? = null,
        val inlineBandWidth: BandWidth? = null
    ) : Route {

        val hasInline: Boolean
            get() = inlineDiameterMm != null &&
                    inlineIsCalibrated != null &&
                    inlineMethod != null &&
                    inlineAccuracyMm != null

        fun toInlineResultData(): InlineResultData? {
            if (!hasInline) return null
            return InlineResultData(
                diameterMm = inlineDiameterMm!!,
                isCalibrated = inlineIsCalibrated!!,
                method = inlineMethod!!,
                accuracyMm = inlineAccuracyMm!!,
                bandWidth = inlineBandWidth ?: BandWidth.NARROW
            )
        }

        companion object {
            fun forSavedIds(ids: List<String>): Export = Export(sizeIds = ids)

            fun forSingleSaved(id: String): Export = Export(sizeIds = listOf(id))

            fun forInline(data: InlineResultData): Export = Export(
                inlineDiameterMm = data.diameterMm,
                inlineIsCalibrated = data.isCalibrated,
                inlineMethod = data.method,
                inlineAccuracyMm = data.accuracyMm,
                inlineBandWidth = data.bandWidth
            )
        }
    }

    @Serializable
    data object Settings : Route

    @Serializable
    data object About : Route

    @Serializable
    data class Placeholder(val title: String) : Route
}
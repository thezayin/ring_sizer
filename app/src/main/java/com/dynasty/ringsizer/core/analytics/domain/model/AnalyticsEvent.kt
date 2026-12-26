package com.dynasty.ringsizer.core.analytics.domain.model

sealed class AnalyticsEvent(
    val name: String,
    val params: Map<String, Any> = emptyMap()
) {
    data class ScreenView(val screenName: String) : AnalyticsEvent(
        name = "screen_view",
        params = mapOf("screen_name" to screenName)
    )

    data object WelcomeGetStarted : AnalyticsEvent("welcome_get_started")
    data object WelcomeSkip : AnalyticsEvent("welcome_skip")

    data class CalibrationStarted(val source: String) : AnalyticsEvent(
        name = "calibration_started",
        params = mapOf("source" to source)
    )

    data class CalibrationReferenceSelected(
        val referenceType: String,
        val coinId: String? = null
    ) : AnalyticsEvent(
        name = "calibration_reference_selected",
        params = buildMap {
            put("reference_type", referenceType)
            if (coinId != null) put("coin_id", coinId)
        }
    )

    data class CalibrationOutlineAdjusted(
        val referenceType: String,
        val adjustMethod: String
    ) : AnalyticsEvent(
        name = "calibration_outline_adjusted",
        params = mapOf(
            "reference_type" to referenceType,
            "adjust_method" to adjustMethod
        )
    )

    data class CalibrationCompleted(
        val referenceType: String,
        val pxPerMm: Double
    ) : AnalyticsEvent(
        name = "calibration_completed",
        params = mapOf(
            "reference_type" to referenceType,
            "px_per_mm" to pxPerMm
        )
    )

    data class CalibrationScaleWarningShown(
        val referenceType: String,
        val ratioOff: Double
    ) : AnalyticsEvent(
        name = "calibration_scale_warning_shown",
        params = mapOf(
            "reference_type" to referenceType,
            "ratio_off" to ratioOff
        )
    )

    data object ScreenConfigChangedDetected : AnalyticsEvent("screen_config_changed_detected")

    data class HomeMethodSelected(val method: String) : AnalyticsEvent(
        name = "home_method_selected",
        params = mapOf("method" to method)
    )

    data class MeasureRingAdjusted(val adjustMethod: String) : AnalyticsEvent(
        name = "measure_ring_adjusted",
        params = mapOf("adjust_method" to adjustMethod)
    )

    data class MeasureRingCompleted(
        val diameterMm: Double,
        val isCalibrated: Boolean,
        val isGiftMode: Boolean
    ) : AnalyticsEvent(
        name = "measure_ring_completed",
        params = mapOf(
            "diameter_mm" to diameterMm,
            "is_calibrated" to isCalibrated,
            "is_gift_mode" to isGiftMode
        )
    )

    data class MeasureStripAdjusted(val adjustMethod: String) : AnalyticsEvent(
        name = "measure_strip_adjusted",
        params = mapOf("adjust_method" to adjustMethod)
    )

    data class StripStepsSkippedToggled(val skipEnabled: Boolean) : AnalyticsEvent(
        name = "strip_steps_skipped_toggled",
        params = mapOf("skip_enabled" to skipEnabled)
    )

    data object StripStepsCompleted : AnalyticsEvent("strip_steps_completed")
    data object StripHowToOpened : AnalyticsEvent("strip_how_to_opened")

    data class MeasureStripCompleted(
        val lengthMm: Double,
        val diameterMm: Double,
        val isCalibrated: Boolean
    ) : AnalyticsEvent(
        name = "measure_strip_completed",
        params = mapOf(
            "length_mm" to lengthMm,
            "diameter_mm" to diameterMm,
            "is_calibrated" to isCalibrated
        )
    )

    data class UnlikelyReadingDialogShown(
        val method: String,
        val diameterMm: Double
    ) : AnalyticsEvent(
        name = "unlikely_reading_dialog_shown",
        params = mapOf(
            "method" to method,
            "diameter_mm" to diameterMm
        )
    )

    data class UnlikelyReadingAction(val action: String) : AnalyticsEvent(
        name = "unlikely_reading_action",
        params = mapOf("action" to action)
    )

    data class ResultViewed(
        val usSize: String,
        val system: String,
        val method: String,
        val isCalibrated: Boolean
    ) : AnalyticsEvent(
        name = "result_viewed",
        params = mapOf(
            "us_size" to usSize,
            "system" to system,
            "method" to method,
            "is_calibrated" to isCalibrated
        )
    )

    data class ResultSystemSwitched(
        val fromSystem: String,
        val toSystem: String
    ) : AnalyticsEvent(
        name = "result_system_switched",
        params = mapOf(
            "from_system" to fromSystem,
            "to_system" to toSystem
        )
    )

    data class ResultBandWidthSelected(val bandWidth: String) : AnalyticsEvent(
        name = "result_band_width_selected",
        params = mapOf("band_width" to bandWidth)
    )

    data class SizeSaved(
        val isReplace: Boolean,
        val method: String,
        val hand: String,
        val finger: String,
        val bandWidth: String,
        val hasNote: Boolean,
        val isGiftMode: Boolean
    ) : AnalyticsEvent(
        name = "size_saved",
        params = mapOf(
            "is_replace" to isReplace,
            "method" to method,
            "hand" to hand,
            "finger" to finger,
            "band_width" to bandWidth,
            "has_note" to hasNote,
            "is_gift_mode" to isGiftMode
        )
    )

    data class SavedSizesSearched(val resultCount: Int) : AnalyticsEvent(
        name = "saved_sizes_searched",
        params = mapOf("result_count" to resultCount)
    )

    data class SavedSizesFiltered(val filterType: String) : AnalyticsEvent(
        name = "saved_sizes_filtered",
        params = mapOf("filter_type" to filterType)
    )

    data class SavedSizeViewed(
        val method: String,
        val isCalibrated: Boolean
    ) : AnalyticsEvent(
        name = "saved_size_viewed",
        params = mapOf(
            "method" to method,
            "is_calibrated" to isCalibrated
        )
    )

    data class SavedSizeEdited(val changedFields: String) : AnalyticsEvent(
        name = "saved_size_edited",
        params = mapOf("changed_fields" to changedFields)
    )

    data class SavedSizeDeleted(val source: String) : AnalyticsEvent(
        name = "saved_size_deleted",
        params = mapOf("source" to source)
    )

    data object SavedSizeDeleteUndone : AnalyticsEvent("saved_size_delete_undone")

    data class SavedSizeMeasureAgain(val method: String) : AnalyticsEvent(
        name = "saved_size_measure_again",
        params = mapOf("method" to method)
    )

    data class PersonCreated(val hasNote: Boolean) : AnalyticsEvent(
        name = "person_created",
        params = mapOf("has_note" to hasNote)
    )

    data class PersonEdited(val hasNote: Boolean) : AnalyticsEvent(
        name = "person_edited",
        params = mapOf("has_note" to hasNote)
    )

    data class PersonDeleted(val action: String) : AnalyticsEvent(
        name = "person_deleted",
        params = mapOf("action" to action)
    )

    data object GiftModeOpened : AnalyticsEvent("gift_mode_opened")

    data class GiftModeAction(
        val action: String,
        val target: String
    ) : AnalyticsEvent(
        name = "gift_mode_action",
        params = mapOf(
            "action" to action,
            "target" to target
        )
    )

    data class GuideArticleOpened(val articleId: String) : AnalyticsEvent(
        name = "guide_article_opened",
        params = mapOf("article_id" to articleId)
    )

    data class ConverterSystemSelected(val system: String) : AnalyticsEvent(
        name = "converter_system_selected",
        params = mapOf("system" to system)
    )

    data class ConverterCopied(val system: String) : AnalyticsEvent(
        name = "converter_copied",
        params = mapOf("system" to system)
    )

    data object ConverterFullChartOpened : AnalyticsEvent("converter_full_chart_opened")

    data class WidthGuideAdjusted(
        val widthMm: Double,
        val baseUsSize: String
    ) : AnalyticsEvent(
        name = "width_guide_adjusted",
        params = mapOf(
            "width_mm" to widthMm,
            "base_us_size" to baseUsSize
        )
    )

    data class ExportFormatSelected(
        val format: String,
        val count: Int
    ) : AnalyticsEvent(
        name = "export_format_selected",
        params = mapOf(
            "format" to format,
            "count" to count
        )
    )

    data class ExportShared(
        val format: String,
        val includeNotes: Boolean,
        val includeAccuracy: Boolean,
        val count: Int
    ) : AnalyticsEvent(
        name = "export_shared",
        params = mapOf(
            "format" to format,
            "include_notes" to includeNotes,
            "include_accuracy" to includeAccuracy,
            "count" to count
        )
    )

    data class ExportSavedToFile(
        val format: String,
        val includeNotes: Boolean,
        val includeAccuracy: Boolean,
        val count: Int
    ) : AnalyticsEvent(
        name = "export_saved_to_file",
        params = mapOf(
            "format" to format,
            "include_notes" to includeNotes,
            "include_accuracy" to includeAccuracy,
            "count" to count
        )
    )

    data class ExportFailed(
        val format: String,
        val reason: String
    ) : AnalyticsEvent(
        name = "export_failed",
        params = mapOf(
            "format" to format,
            "reason" to reason
        )
    )

    data class SettingChanged(
        val key: String,
        val value: String
    ) : AnalyticsEvent(
        name = "setting_changed",
        params = mapOf(
            "key" to key,
            "value" to value
        )
    )

    data class BackupSaved(val sizeCount: Int) : AnalyticsEvent(
        name = "backup_saved",
        params = mapOf("size_count" to sizeCount)
    )

    data class BackupRestored(
        val mode: String,
        val sizeCount: Int
    ) : AnalyticsEvent(
        name = "backup_restored",
        params = mapOf(
            "mode" to mode,
            "size_count" to sizeCount
        )
    )

    data class BackupRestoreFailed(val reason: String) : AnalyticsEvent(
        name = "backup_restore_failed",
        params = mapOf("reason" to reason)
    )

    data object DeleteAllDataConfirmed : AnalyticsEvent("delete_all_data_confirmed")

    data class AboutLinkOpened(val item: String) : AnalyticsEvent(
        name = "about_link_opened",
        params = mapOf("item" to item)
    )
}
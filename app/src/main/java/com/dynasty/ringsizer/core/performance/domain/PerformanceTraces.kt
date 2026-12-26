package com.dynasty.ringsizer.core.performance.domain

/**
 * Names of every custom trace the app emits.
 *
 * Firebase Performance auto-collects `_app_start` (cold / warm / hot)
 * and `_ui_loading` (slow frames + screen render time). Those auto traces
 * are not duplicated here — this object only names traces for work that
 * the SDK does not already measure.
 *
 * Each constant is a stable string. Never rename one — historical data
 * in the Firebase console would fragment. Add new ones as features are
 * built; do not repurpose.
 *
 * Traces are documented with their expected attributes. Attributes must
 * stay under Firebase limits: 5 custom attributes per trace, 40-char key,
 * 100-char value.
 */
object PerformanceTraces {

    /** DataStore write of a calibration. Attrs: reference_type, is_recalibration */
    const val CALIBRATION_SAVE = "calibration_save"

    /** First Home snapshot once app opens. Attrs: has_saved_size */
    const val FIRST_HOME_SNAPSHOT = "first_home_snapshot"

    /** PDF export — PDF render + file write. Attrs: count */
    const val EXPORT_PDF = "export_pdf"

    /** CSV export — formatting + file write. Attrs: count */
    const val EXPORT_CSV = "export_csv"

    /** Backup file write. Attrs: size_count */
    const val BACKUP_SAVE = "backup_save"

    /** Backup restore — file read + JSON parse + DB transaction. Attrs: mode, size_count */
    const val BACKUP_RESTORE = "backup_restore"
}

/**
 * Attribute keys used across traces. Reusing keys lets the Firebase
 * console filter and slice consistently across trace names.
 */
object PerformanceAttributes {
    const val REFERENCE_TYPE = "reference_type"
    const val IS_RECALIBRATION = "is_recalibration"
    const val HAS_SAVED_SIZE = "has_saved_size"
    const val COUNT = "count"
    const val SIZE_COUNT = "size_count"
    const val MODE = "mode"
}
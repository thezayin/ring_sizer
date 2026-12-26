package com.dynasty.ringsizer.core.database.backup

/**
 * How a backup restore combines with the data already on the device.
 */
enum class RestoreMode {
    /**
     * Keep everything on the device. People whose names already exist are
     * not duplicated — their backups are remapped to the existing row.
     * Sizes from the backup are added.
     */
    MERGE,

    /**
     * Wipe saved sizes and all people except "Me", then load the backup.
     * The "Me" row keeps its ID; its note is updated from the backup if
     * the backup contains a "Me" entry.
     */
    REPLACE
}

/**
 * Result of a restore operation, for reporting to the user.
 */
data class RestoreResult(
    val peopleAdded: Int,
    val sizeCount: Int,
    val skippedSizeCount: Int
)
package com.dynasty.ringsizer.core.database.backup

import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import kotlinx.serialization.Serializable

@Serializable
data class BackupPayload(
    val formatVersion: Int = CURRENT_FORMAT_VERSION,
    val exportedAtMillis: Long,
    val people: List<PersonEntity>,
    val savedSizes: List<SavedSizeEntity>
) {
    companion object {
        const val CURRENT_FORMAT_VERSION = 1
    }
}
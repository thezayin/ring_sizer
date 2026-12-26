package com.dynasty.ringsizer.features.settings.data.export

import com.dynasty.ringsizer.core.common.export.InlineResultData
import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.database.dao.PersonDao
import com.dynasty.ringsizer.core.database.dao.SavedSizeDao
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.settings.domain.export.ExportItem

class ExportItemBuilder(
    private val savedSizeDao: SavedSizeDao,
    private val personDao: PersonDao
) {

    suspend fun fromSavedIds(sizeIds: List<String>): List<ExportItem> {
        val allSizes = savedSizeDao.getAll()
        val entities = if (sizeIds.isEmpty()) {
            allSizes
        } else {
            val sizesById = allSizes.associateBy { it.id }
            sizeIds.mapNotNull { id -> sizesById[id] }
        }
        if (entities.isEmpty()) return emptyList()

        val peopleById = personDao.getAll().associateBy { it.id }
        return entities.map { entity ->
            buildFromEntity(entity, peopleById[entity.personId])
        }
    }

    suspend fun fromInline(data: InlineResultData): List<ExportItem> {
        return listOf(buildFromInline(data))
    }

    private fun buildFromEntity(
        entity: SavedSizeEntity,
        person: PersonEntity?
    ): ExportItem {
        val conversion = RingSizingMath.convertFromDiameter(entity.diameterMm)

        return ExportItem(
            name = entity.name,
            personName = person?.name ?: PersonEntity.ME_DEFAULT_NAME,
            handLabel = handLabel(entity.hand),
            fingerLabel = fingerLabel(entity.finger),
            diameterMm = entity.diameterMm,
            circumferenceMm = entity.circumferenceMm,
            usLabel = conversion.usLabel,
            ukLabel = conversion.ukLabel,
            euLabel = conversion.euLabel,
            jpLabel = conversion.jpLabel,
            methodLabel = methodLabel(entity.method),
            bandWidthLabel = bandWidthLabel(entity.bandWidth),
            isCalibrated = entity.isCalibrated,
            accuracyMm = entity.accuracyValueMm,
            dateMillis = entity.createdAt,
            note = entity.note
        )
    }

    private fun buildFromInline(data: InlineResultData): ExportItem {
        val conversion = RingSizingMath.convertFromDiameter(data.diameterMm)
        return ExportItem(
            name = "My ring",
            personName = PersonEntity.ME_DEFAULT_NAME,
            handLabel = "Right",
            fingerLabel = "Ring",
            diameterMm = data.diameterMm,
            circumferenceMm = conversion.circumferenceMm,
            usLabel = conversion.usLabel,
            ukLabel = conversion.ukLabel,
            euLabel = conversion.euLabel,
            jpLabel = conversion.jpLabel,
            methodLabel = methodLabel(data.method.name),
            bandWidthLabel = bandWidthLabel(data.bandWidth.name),
            isCalibrated = data.isCalibrated,
            accuracyMm = data.accuracyMm,
            dateMillis = System.currentTimeMillis(),
            note = ""
        )
    }

    private fun methodLabel(name: String): String =
        runCatching { MeasureMethod.valueOf(name) }.getOrNull()?.let {
            when (it) {
                MeasureMethod.MATCH_RING -> "Match a ring"
                MeasureMethod.PAPER_STRIP -> "Paper strip"
            }
        } ?: name

    private fun handLabel(name: String): String =
        runCatching { Hand.valueOf(name) }.getOrNull()?.let {
            when (it) {
                Hand.RIGHT -> "Right"
                Hand.LEFT -> "Left"
            }
        } ?: name

    private fun fingerLabel(name: String): String =
        runCatching { Finger.valueOf(name) }.getOrNull()?.let {
            when (it) {
                Finger.THUMB -> "Thumb"
                Finger.INDEX -> "Index"
                Finger.MIDDLE -> "Middle"
                Finger.RING -> "Ring"
                Finger.LITTLE -> "Little"
            }
        } ?: name

    private fun bandWidthLabel(name: String): String =
        runCatching { BandWidth.valueOf(name) }.getOrNull()?.let {
            when (it) {
                BandWidth.NARROW -> "Under 6 mm"
                BandWidth.MEDIUM -> "6 to 7.9 mm"
                BandWidth.WIDE -> "8 mm or more"
            }
        } ?: name
}
package com.dynasty.ringsizer.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "saved_sizes",
    foreignKeys = [
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["person_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["person_id"])]
)
data class SavedSizeEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "person_id")
    val personId: String,
    val name: String,
    @ColumnInfo(name = "diameter_mm")
    val diameterMm: Double,
    @ColumnInfo(name = "circumference_mm")
    val circumferenceMm: Double,
    @ColumnInfo(name = "us_size")
    val usSize: Double,
    val method: String,
    @ColumnInfo(name = "band_width")
    val bandWidth: String,
    @ColumnInfo(name = "is_calibrated")
    val isCalibrated: Boolean,
    @ColumnInfo(name = "accuracy_value_mm")
    val accuracyValueMm: Double,
    val hand: String,
    val finger: String,
    val note: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
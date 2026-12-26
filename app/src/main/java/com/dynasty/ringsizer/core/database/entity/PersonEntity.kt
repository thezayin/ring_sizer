package com.dynasty.ringsizer.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "people",
    indices = [Index(value = ["name"], unique = true)]
)
data class PersonEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val note: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "is_me")
    val isMe: Boolean = false
) {
    companion object {
        const val ME_ID = "person_me"
        const val ME_DEFAULT_NAME = "Me"
    }
}
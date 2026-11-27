package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video_records")
data class VideoRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val filePath: String,
    val sourceUrl: String,
    val platformName: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val hasLogoMerged: Boolean,
    val isEdited: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

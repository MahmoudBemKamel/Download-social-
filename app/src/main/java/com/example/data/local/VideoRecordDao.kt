package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoRecordDao {
    @Query("SELECT * FROM video_records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<VideoRecordEntity>>

    @Query("SELECT * FROM video_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): VideoRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: VideoRecordEntity): Long

    @Query("DELETE FROM video_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}

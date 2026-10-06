package com.pulse.mobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY timestamp DESC")
    fun observeEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM event_cache_metadata WHERE id = 1")
    fun observeMetadata(): Flow<EventCacheMetadata?>

    @Query("DELETE FROM events")
    suspend fun deleteAllEvents()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateMetadata(metadata: EventCacheMetadata)

    @Transaction
    suspend fun replaceCache(events: List<EventEntity>, metadata: EventCacheMetadata) {
        deleteAllEvents()
        insertEvents(events)
        updateMetadata(metadata)
    }
}

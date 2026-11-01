package com.pulse.mobile.data

import com.pulse.mobile.data.local.EventCacheMetadata
import com.pulse.mobile.data.local.EventDao
import com.pulse.mobile.data.local.EventEntity
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.repository.EventFeedSnapshot
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

interface EventLocalStore {
    fun observeSnapshot(): Flow<EventFeedSnapshot>
    suspend fun currentSnapshot(): EventFeedSnapshot = observeSnapshot().first()
    suspend fun replaceCache(events: List<PulseEvent>, refreshedAt: Instant)
}

class RoomEventLocalStore(private val eventDao: EventDao) : EventLocalStore {
    override fun observeSnapshot(): Flow<EventFeedSnapshot> =
        combine(eventDao.observeEvents(), eventDao.observeMetadata()) { events, metadata ->
            EventFeedSnapshot(
                events = events.map(EventEntity::toDomain),
                refreshedAt = metadata?.refreshedAt?.let(Instant::ofEpochMilli)
            )
        }

    override suspend fun replaceCache(
        events: List<PulseEvent>,
        refreshedAt: Instant
    ) {
        eventDao.replaceCache(
            events = events.map(EventEntity::fromDomain),
            metadata = EventCacheMetadata(refreshedAt = refreshedAt.toEpochMilli())
        )
    }

}

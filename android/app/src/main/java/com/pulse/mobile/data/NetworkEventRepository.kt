package com.pulse.mobile.data

import com.pulse.mobile.data.remote.EventApi
import com.pulse.mobile.domain.repository.EventRepository
import com.pulse.mobile.domain.repository.EventFeedSnapshot
import com.pulse.mobile.domain.repository.EventRefreshResult
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class NetworkEventRepository(
    private val eventApi: EventApi,
    private val localStore: EventLocalStore,
    private val now: () -> Instant = Instant::now
) : EventRepository {
    private val refreshMutex = Mutex()

    override fun observeEvents(): Flow<EventFeedSnapshot> = localStore.observeSnapshot()

    override suspend fun refresh(): EventRefreshResult = refreshMutex.withLock {
        try {
            val events = eventApi.getEvents(hours = CACHE_HOURS)
                .map { it.toDomain() }
            localStore.replaceCache(events, now())
            EventRefreshResult.Success
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            EventRefreshResult.Failure
        }
    }

    private companion object {
        const val CACHE_HOURS = 168
    }
}

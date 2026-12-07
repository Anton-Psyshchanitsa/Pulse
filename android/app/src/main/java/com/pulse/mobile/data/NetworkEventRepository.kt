package com.pulse.mobile.data

import android.util.Log
import com.pulse.mobile.data.remote.EventApi
import com.pulse.mobile.domain.repository.EventRepository
import com.pulse.mobile.domain.repository.EventFeedSnapshot
import com.pulse.mobile.domain.repository.EventRefreshResult
import com.pulse.mobile.domain.model.PulseEvent
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class NetworkEventRepository(
    private val eventApi: EventApi,
    private val localStore: EventLocalStore,
    private val onRefreshError: (Exception) -> Unit = {
        Log.e(TAG, "Failed to refresh events from backend", it)
    },
    private val onNewEvents: suspend (List<PulseEvent>) -> Unit = {},
    private val now: () -> Instant = Instant::now
) : EventRepository {
    private val refreshMutex = Mutex()

    override fun observeEvents(): Flow<EventFeedSnapshot> = localStore.observeSnapshot()

    override suspend fun refresh(): EventRefreshResult = refreshMutex.withLock {
        try {
            val previous = localStore.currentSnapshot()
            val events = eventApi.getEvents(hours = CACHE_HOURS)
                .map { it.toDomain() }
            localStore.replaceCache(events, now())
            if (previous.refreshedAt != null) {
                val knownIds = previous.events.mapTo(mutableSetOf()) { it.sourceEventId }
                val addedEvents = events.filterNot { it.sourceEventId in knownIds }
                if (addedEvents.isNotEmpty()) {
                    try {
                        onNewEvents(addedEvents)
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (exception: Exception) {
                        Log.e(TAG, "Failed to notify about new events", exception)
                    }
                }
            }
            EventRefreshResult.Success
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            onRefreshError(exception)
            EventRefreshResult.Failure
        }
    }

    private companion object {
        const val TAG = "NetworkEventRepository"
        const val CACHE_HOURS = 62 * 24
    }
}

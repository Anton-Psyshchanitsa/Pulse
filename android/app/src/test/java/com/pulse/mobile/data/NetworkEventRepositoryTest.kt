package com.pulse.mobile.data

import com.pulse.mobile.data.remote.EventApi
import com.pulse.mobile.data.remote.EventDto
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.repository.EventFeedSnapshot
import com.pulse.mobile.domain.repository.EventRefreshResult
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkEventRepositoryTest {
    private val refreshedAt = Instant.parse("2026-10-06T17:00:00Z")
    private val event = PulseEvent(
        id = 7,
        sourceEventId = "eonet-7",
        type = EventType.FIRE,
        title = "Fire",
        description = "",
        latitude = 1.0,
        longitude = 2.0,
        country = "",
        region = "",
        timestamp = refreshedAt,
        severity = EventSeverity.MEDIUM,
        source = "NASA EONET",
        sourceUrl = null
    )

    @Test
    fun successfulRefreshReplacesTheRoomSnapshotAndTimestamp() = runBlocking {
        val store = FakeEventStore()
        val api = FakeEventApi(response = listOf(event.toDto()))
        val repository = NetworkEventRepository(api, store) { refreshedAt }

        assertEquals(EventRefreshResult.Success, repository.refresh())
        assertEquals(168, api.requestedHours)
        assertEquals(EventFeedSnapshot(listOf(event), refreshedAt), store.snapshot.value)
    }

    @Test
    fun networkFailurePreservesCachedEventsAndReportsFailure() = runBlocking {
        val cached = event.copy(id = 8)
        val store = FakeEventStore(EventFeedSnapshot(listOf(cached), refreshedAt))
        val repository = NetworkEventRepository(
            FakeEventApi(fail = true),
            store,
            onRefreshError = {}
        ) { refreshedAt }

        assertEquals(EventRefreshResult.Failure, repository.refresh())
        assertEquals(EventFeedSnapshot(listOf(cached), refreshedAt), store.snapshot.value)
    }

    @Test
    fun successfulEmptyFeedClearsCacheInsteadOfFallingBackToDemoData() = runBlocking {
        val store = FakeEventStore(EventFeedSnapshot(listOf(event), refreshedAt))
        val repository = NetworkEventRepository(FakeEventApi(response = emptyList()), store) {
            refreshedAt.plusSeconds(30)
        }

        assertEquals(EventRefreshResult.Success, repository.refresh())
        assertEquals(EventFeedSnapshot(emptyList(), refreshedAt.plusSeconds(30)), store.snapshot.value)
    }

    @Test
    fun malformedEventResponseFailsWithoutReplacingTheCachedSnapshot() = runBlocking {
        val cached = event.copy(id = 8)
        val store = FakeEventStore(EventFeedSnapshot(listOf(cached), refreshedAt))
        val malformed = event.toDto().copy(latitude = 100.0)
        val repository = NetworkEventRepository(
            FakeEventApi(response = listOf(malformed)),
            store,
            onRefreshError = {}
        ) { refreshedAt.plusSeconds(30) }

        assertEquals(EventRefreshResult.Failure, repository.refresh())
        assertEquals(EventFeedSnapshot(listOf(cached), refreshedAt), store.snapshot.value)
    }

    private class FakeEventStore(
        initial: EventFeedSnapshot = EventFeedSnapshot(emptyList(), null)
    ) : EventLocalStore {
        val snapshot = MutableStateFlow(initial)

        override fun observeSnapshot(): Flow<EventFeedSnapshot> = snapshot

        override suspend fun replaceCache(events: List<PulseEvent>, refreshedAt: Instant) {
            snapshot.value = EventFeedSnapshot(events, refreshedAt)
        }
    }

    private class FakeEventApi(
        private val response: List<EventDto> = emptyList(),
        private val fail: Boolean = false
    ) : EventApi {
        var requestedHours: Int? = null

        override suspend fun getEvents(
            hours: Int,
            types: String?,
            severity: String?,
            query: String?
        ): List<EventDto> {
            requestedHours = hours
            if (fail) throw IllegalStateException("network unavailable")
            return response
        }

        override suspend fun getEventsInArea(
            minLatitude: Double,
            maxLatitude: Double,
            minLongitude: Double,
            maxLongitude: Double,
            hours: Int
        ): List<EventDto> = emptyList()
    }

    private fun PulseEvent.toDto() = EventDto(
        id = id,
        sourceEventId = sourceEventId,
        type = type,
        title = title,
        description = description,
        latitude = latitude,
        longitude = longitude,
        country = country,
        region = region,
        timestamp = timestamp,
        severity = severity,
        source = source,
        sourceUrl = sourceUrl
    )
}

package com.pulse.mobile.domain.repository

import kotlinx.coroutines.flow.Flow

interface EventRepository {
    fun observeEvents(): Flow<EventFeedSnapshot>
    suspend fun refresh(): EventRefreshResult
}

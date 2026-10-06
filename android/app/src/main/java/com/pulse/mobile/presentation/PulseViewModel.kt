package com.pulse.mobile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.model.TimeRange
import com.pulse.mobile.domain.repository.EventRepository
import com.pulse.mobile.domain.repository.EventRefreshResult
import com.pulse.mobile.domain.usecase.FilterEvents
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PulseViewModel(
    private val eventRepository: EventRepository,
    private val filterEvents: FilterEvents = FilterEvents()
) : ViewModel() {
    private val _uiState = MutableStateFlow(PulseUiState())
    val uiState: StateFlow<PulseUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            eventRepository.observeEvents().collect { snapshot ->
                val stale = snapshot.refreshedAt?.let {
                    Duration.between(it, Instant.now()) > STALE_AFTER
                } ?: false
                _uiState.update {
                    it.copy(
                        events = snapshot.events,
                        hasLoaded = snapshot.refreshedAt != null,
                        isStale = stale,
                        lastUpdated = snapshot.refreshedAt
                    )
                }
            }
        }
        refresh()
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = false) }
            when (eventRepository.refresh()) {
                EventRefreshResult.Success -> _uiState.update {
                    it.copy(isRefreshing = false, error = false)
                }
                EventRefreshResult.Failure -> _uiState.update {
                    it.copy(isRefreshing = false, error = true)
                }
            }
        }
    }

    fun selectCategory(category: EventCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun selectTimeRange(timeRange: TimeRange) {
        _uiState.update { it.copy(timeRange = timeRange) }
    }

    fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun selectEvent(event: PulseEvent?) {
        _uiState.update { it.copy(selectedEvent = event) }
    }

    fun filteredEvents(now: Instant = Instant.now()): List<PulseEvent> =
        _uiState.value.let { state ->
            filterEvents(
                events = state.events,
                category = state.category,
                timeRange = state.timeRange,
                query = state.query,
                now = now
            )
        }

    private companion object {
        val STALE_AFTER: Duration = Duration.ofMinutes(30)
    }
}

class PulseViewModelFactory(
    private val eventRepository: EventRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass == PulseViewModel::class.java)
        return modelClass.cast(PulseViewModel(eventRepository))
    }
}

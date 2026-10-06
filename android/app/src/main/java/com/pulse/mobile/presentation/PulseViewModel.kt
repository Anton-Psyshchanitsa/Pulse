package com.pulse.mobile.presentation

import androidx.lifecycle.ViewModel
import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.model.TimeRange
import com.pulse.mobile.domain.repository.EventRepository
import com.pulse.mobile.domain.usecase.FilterEvents
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PulseViewModel(
    private val eventRepository: EventRepository,
    private val filterEvents: FilterEvents = FilterEvents()
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        PulseUiState(events = eventRepository.getEvents())
    )
    val uiState: StateFlow<PulseUiState> = _uiState.asStateFlow()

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
}

class PulseViewModelFactory(
    private val eventRepository: EventRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass == PulseViewModel::class.java)
        return modelClass.cast(PulseViewModel(eventRepository))
    }
}

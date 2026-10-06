package com.pulse.mobile.domain.repository

import com.pulse.mobile.domain.model.PulseEvent

interface EventRepository {
    fun getEvents(): List<PulseEvent>
}

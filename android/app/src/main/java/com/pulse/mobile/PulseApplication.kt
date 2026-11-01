package com.pulse.mobile

import android.app.Application
import androidx.room.Room
import com.pulse.mobile.data.NetworkEventRepository
import com.pulse.mobile.data.RoomEventLocalStore
import com.pulse.mobile.data.local.PulseDatabase
import com.pulse.mobile.data.map.MapTileNetwork
import com.pulse.mobile.data.notifications.EventAlertNotifier
import com.pulse.mobile.data.remote.PulseNetwork
import com.pulse.mobile.data.settings.DataStoreSettingsRepository
import com.pulse.mobile.domain.repository.EventRepository
import com.pulse.mobile.domain.repository.SettingsRepository
import org.maplibre.android.MapLibre

class PulseApplication : Application() {
    lateinit var eventRepository: EventRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        MapLibre.getInstance(applicationContext)
        MapTileNetwork.configure(applicationContext)
        settingsRepository = DataStoreSettingsRepository(applicationContext)
        val eventAlertNotifier = EventAlertNotifier(applicationContext, settingsRepository)
        val database = Room.databaseBuilder(
            applicationContext,
            PulseDatabase::class.java,
            "pulse-events.db"
        ).build()
        eventRepository = NetworkEventRepository(
            eventApi = PulseNetwork.createApi(BuildConfig.PULSE_API_BASE_URL),
            localStore = RoomEventLocalStore(database.eventDao()),
            onNewEvents = eventAlertNotifier::notifyNewEvents
        )
    }
}

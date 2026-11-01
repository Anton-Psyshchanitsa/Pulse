package com.pulse.mobile.data.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pulse.mobile.MainActivity
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

class EventAlertNotifier(
    context: Context,
    private val settingsRepository: SettingsRepository
) {
    private val appContext = context.applicationContext

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = appContext.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    appContext.getString(R.string.notifications_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = appContext.getString(R.string.notifications_channel_description)
                }
            )
        }
    }

    suspend fun notifyNewEvents(events: List<PulseEvent>) {
        val settings = settingsRepository.observeSettings().first()
        if (!settings.notificationsEnabled) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Notification permission is not granted")
            return
        }

        val eligible = events.filter {
            it.severity == EventSeverity.CRITICAL ||
                (!settings.criticalAlertsOnly && it.severity == EventSeverity.HIGH)
        }
        if (eligible.isEmpty()) return

        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = appContext.resources.getQuantityString(
            R.plurals.notification_new_events,
            eligible.size,
            eligible.size
        )
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(eligible.first().title)
            .setNumber(eligible.size)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        const val TAG = "PulseNotifications"
        const val CHANNEL_ID = "pulse_event_alerts"
        const val NOTIFICATION_ID = 1001
    }
}

package com.pulse.mobile.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import android.util.Log
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.OfflinePlaceResolver
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.presentation.PulseViewModel
import com.pulse.mobile.presentation.SettingsUiState
import com.pulse.mobile.presentation.SettingsViewModel
import com.pulse.mobile.ui.components.FeedStatus
import com.pulse.mobile.ui.screens.EventDetailScreen
import com.pulse.mobile.ui.screens.EventTimelineScreen
import com.pulse.mobile.ui.screens.MapExplorerScreen
import com.pulse.mobile.ui.screens.SettingsScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class PulseDestination(
    val route: String,
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    MAP("map", R.string.nav_map, Icons.Outlined.Home),
    TIMELINE("timeline", R.string.nav_timeline, Icons.AutoMirrored.Outlined.List),
    SETTINGS("settings", R.string.nav_settings, Icons.Outlined.Settings)
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PulseApp(
    viewModel: PulseViewModel,
    settingsViewModel: SettingsViewModel,
    settingsState: SettingsUiState
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val placeResolver by produceState<OfflinePlaceResolver?>(null, context) {
        value = withContext(Dispatchers.IO) {
            try {
                OfflinePlaceResolver.fromAssets(context.assets)
            } catch (error: Exception) {
                Log.e("PulseApp", "Failed to load offline place data", error)
                null
            }
        }
    }
    val locatedEvents by produceState(uiState.events, uiState.events, placeResolver) {
        val events = uiState.events
        val resolver = placeResolver
        value = withContext(Dispatchers.Default) {
            events.map { event ->
                val location = resolver?.displayPlace(
                    event.latitude,
                    event.longitude,
                    event.country
                )
                if (location.isNullOrBlank() || location == event.country) event
                else event.copy(country = location)
            }
        }
    }
    val visibleEvents = remember(
        locatedEvents,
        uiState.category,
        uiState.timeRange,
        uiState.query
    ) {
        viewModel.filteredEvents(uiState.copy(events = locatedEvents))
    }
    val orbitSource = when {
        uiState.error -> if (uiState.events.isNotEmpty()) "cache" else "error"
        uiState.isRefreshing -> if (uiState.events.isNotEmpty()) "cache" else "loading"
        uiState.isStale -> "cache"
        uiState.hasLoaded -> "live"
        uiState.events.isNotEmpty() -> "cache"
        else -> "loading"
    }
    val navController = rememberNavController()
    var focusedEventId by rememberSaveable { mutableStateOf<Long?>(null) }
    var globeReturnToken by rememberSaveable { mutableIntStateOf(0) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isEventDetail = currentDestination?.route == EVENT_DETAIL_ROUTE
    val openEvent: (Long) -> Unit = { eventId ->
        locatedEvents.firstOrNull { it.id == eventId }?.let { event ->
            focusedEventId = eventId
            viewModel.selectEvent(event)
            if (!isEventDetail) {
                navController.navigate(EVENT_DETAIL_ROUTE) {
                    launchSingleTop = true
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp
            Scaffold(
                bottomBar = {
                    if (!useNavigationRail && !isEventDetail) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            PulseDestination.entries.forEach { destination ->
                                val selected = currentDestination
                                    ?.hierarchy
                                    ?.any { it.route == destination.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navController.navigateTo(destination.route) },
                                    icon = {
                                        androidx.compose.material3.Icon(
                                            destination.icon,
                                            contentDescription = stringResource(destination.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(destination.labelRes)) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail && !isEventDetail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            PulseDestination.entries.forEach { destination ->
                                val selected = currentDestination
                                    ?.hierarchy
                                    ?.any { it.route == destination.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navController.navigateTo(destination.route) },
                                    icon = {
                                        androidx.compose.material3.Icon(
                                            destination.icon,
                                            contentDescription = stringResource(destination.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(destination.labelRes)) }
                                )
                            }
                        }
                    }

                    Column(Modifier.weight(1f)) {
                        FeedStatus(
                            state = uiState,
                            onRefresh = viewModel::refresh
                        )
                        Spacer(Modifier.height(4.dp))
                        NavHost(
                            navController = navController,
                            startDestination = PulseDestination.MAP.route,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(PulseDestination.MAP.route) {
                                MapExplorerScreen(
                                    events = visibleEvents,
                                    source = orbitSource,
                                    focusedEventId = focusedEventId,
                                    returnToken = globeReturnToken,
                                    detailVisible = isEventDetail,
                                    onEventOpen = openEvent,
                                    onSelectionCleared = {
                                        focusedEventId = null
                                        viewModel.selectEvent(null)
                                    }
                                )
                            }
                            composable(PulseDestination.TIMELINE.route) {
                                EventTimelineScreen(
                                    events = visibleEvents,
                                    category = uiState.category,
                                    timeRange = uiState.timeRange,
                                    query = uiState.query,
                                    onCategorySelected = viewModel::selectCategory,
                                    onTimeRangeSelected = viewModel::selectTimeRange,
                                    onQueryChanged = viewModel::updateQuery,
                                    onEventSelected = { event -> openEvent(event.id) }
                                )
                            }
                            composable(PulseDestination.SETTINGS.route) {
                                SettingsScreen(
                                    state = settingsState,
                                    onThemeSelected = settingsViewModel::setTheme,
                                    onLanguageSelected = settingsViewModel::setLanguage,
                                    onNotificationsChanged = settingsViewModel::setNotificationsEnabled,
                                    onCriticalAlertsOnlyChanged = settingsViewModel::setCriticalAlertsOnly
                                )
                            }
                            composable(route = EVENT_DETAIL_ROUTE) {
                                val event = locatedEvents.firstOrNull { it.id == focusedEventId }
                                if (event != null) {
                                    val nearbyEvents = nearbyEvents(event, visibleEvents)
                                    EventDetailScreen(
                                        event = event,
                                        nearbyEvents = nearbyEvents,
                                        onEventSelected = openEvent,
                                        onBack = {
                                            viewModel.selectEvent(null)
                                            globeReturnToken++
                                            navController.popBackStack()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun nearbyEvents(event: PulseEvent, events: List<PulseEvent>): List<PulseEvent> {
    val eventLatitude = Math.toRadians(event.latitude)
    val eventLongitude = Math.toRadians(event.longitude)
    val minDot = kotlin.math.cos(Math.toRadians(4.2))
    return events.asSequence()
        .filter { it.id != event.id }
        .filter { candidate ->
            val latitude = Math.toRadians(candidate.latitude)
            val longitude = Math.toRadians(candidate.longitude)
            kotlin.math.sin(eventLatitude) * kotlin.math.sin(latitude) +
                kotlin.math.cos(eventLatitude) * kotlin.math.cos(latitude) *
                kotlin.math.cos(longitude - eventLongitude) > minDot
        }
        .sortedBy { candidate ->
            val latitude = Math.toRadians(candidate.latitude)
            val longitude = Math.toRadians(candidate.longitude)
            1.0 - (
                kotlin.math.sin(eventLatitude) * kotlin.math.sin(latitude) +
                    kotlin.math.cos(eventLatitude) * kotlin.math.cos(latitude) *
                    kotlin.math.cos(longitude - eventLongitude)
                )
        }
        .toList()
}

private const val EVENT_DETAIL_ROUTE = "event"

private fun androidx.navigation.NavHostController.navigateTo(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

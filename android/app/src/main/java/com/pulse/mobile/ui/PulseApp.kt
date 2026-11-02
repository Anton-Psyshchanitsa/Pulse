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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pulse.mobile.R
import com.pulse.mobile.presentation.PulseViewModel
import com.pulse.mobile.presentation.SettingsUiState
import com.pulse.mobile.presentation.SettingsViewModel
import com.pulse.mobile.ui.components.FeedStatus
import com.pulse.mobile.ui.screens.EventDetailsSheet
import com.pulse.mobile.ui.screens.EventTimelineScreen
import com.pulse.mobile.ui.screens.MapExplorerScreen
import com.pulse.mobile.ui.screens.SettingsScreen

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
    val visibleEvents = remember(
        uiState.events,
        uiState.category,
        uiState.timeRange,
        uiState.query
    ) {
        viewModel.filteredEvents(uiState)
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
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp
            Scaffold(
                bottomBar = {
                    if (!useNavigationRail) {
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
                    if (useNavigationRail) {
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
                                    onEventOpen = { eventId ->
                                        uiState.events.firstOrNull { it.id == eventId }?.let {
                                            viewModel.selectEvent(it)
                                        }
                                    },
                                    onSelectionCleared = { viewModel.selectEvent(null) }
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
                                    onEventSelected = viewModel::selectEvent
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
                        }
                    }
                }
            }

            uiState.selectedEvent?.let { event ->
                ModalBottomSheet(
                    onDismissRequest = { viewModel.selectEvent(null) },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    EventDetailsSheet(event = event)
                }
            }
        }
    }
}

private fun androidx.navigation.NavHostController.navigateTo(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

package com.hcworks.madhvadvija.ui

import com.hcworks.madhvadvija.designsystem.Size

import com.hcworks.madhvadvija.designsystem.Lines

import com.hcworks.madhvadvija.designsystem.Grid

import com.hcworks.madhvadvija.designsystem.Space

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.onboarding.OnboardingViewModel
import com.hcworks.madhvadvija.ui.onboarding.OnboardingScreen
import com.hcworks.madhvadvija.ui.dashboard.DashboardScreen
import com.hcworks.madhvadvija.ui.dashboard.DashboardViewModel
import com.hcworks.madhvadvija.ui.guide.SandhyaGuideScreen
import com.hcworks.madhvadvija.ui.guide.SandhyaGuideViewModel
import com.hcworks.madhvadvija.ui.practice.NityanushthanaScreen
import com.hcworks.madhvadvija.ui.practice.PathanaScreen
import com.hcworks.madhvadvija.ui.practice.PracticeViewModel
import com.hcworks.madhvadvija.ui.progress.ProgressScreen
import com.hcworks.madhvadvija.ui.progress.ProgressViewModel
import com.hcworks.madhvadvija.ui.resources.ResourcesScreen
import com.hcworks.madhvadvija.ui.resources.ResourcesViewModel
import com.hcworks.madhvadvija.ui.settings.SettingsScreen
import com.hcworks.madhvadvija.ui.settings.SettingsViewModel
import com.hcworks.madhvadvija.designsystem.DvijaText

/** Typed destinations (spec section 4). Settings sits in the top app bar, not in the bottom bar. */
enum class Destination(val route: String, val label: Int, val icon: Int) {
    DASHBOARD("dashboard", R.string.nav_dashboard, R.drawable.ic_dashboard),
    NITYANUSHTHANA("nityanushthana", R.string.nav_nityanushthana, R.drawable.ic_sun),
    PATHANA("pathana", R.string.nav_pathana, R.drawable.ic_japa_eda),
    PROGRESS("progress", R.string.nav_progress, R.drawable.ic_nav_calendar),
    RESOURCES("resources", R.string.nav_resources, R.drawable.ic_nav_library),
    SETTINGS("settings", R.string.nav_settings, R.drawable.ic_nav_settings),
    /** Opened from the Sandhya card on Nityanushthana; not in the bottom bar. */
    SANDHYA_GUIDE("sandhya_guide", R.string.guide_title, R.drawable.ic_menu_book),
}

private val BarDestinations = listOf(
    Destination.DASHBOARD,
    Destination.NITYANUSHTHANA,
    Destination.PATHANA,
    Destination.PROGRESS,
    Destination.RESOURCES,
)

/** Short labels for the bottom bar, so the names do not break mid-word on a phone. The screens keep full names. */
private fun barLabel(d: Destination): Int = when (d) {
    Destination.NITYANUSHTHANA -> R.string.nav_bar_nityanushthana
    Destination.PATHANA -> R.string.nav_bar_pathana
    else -> d.label
}

/**
 * Root: onboarding until the profile is complete, then the portrait shell with a bottom navigation bar.
 * Room decides which one shows, so a relaunch after Finish goes straight to the dashboard.
 * Only content readers (stotra, mantra and ritual text) may switch to landscape; see ReaderOrientation.
 */
@Composable
fun AppRoot(container: AppContainer) {
    val complete by container.profiles.observeOnboardingComplete().collectAsStateWithLifecycle(initialValue = null)
    when (complete) {
        null -> Box(Modifier.fillMaxSize())
        false -> {
            val viewModel: OnboardingViewModel = viewModel { OnboardingViewModel(container) }
            OnboardingScreen(viewModel = viewModel, onFinished = {})
        }
        true -> MainShell(container)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShell(container: AppContainer) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val current = Destination.entries.firstOrNull { it.route == entry?.destination?.route } ?: Destination.DASHBOARD

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { DvijaText(stringResource(current.label), style = MaterialTheme.typography.titleLarge) },
            actions = {
                IconButton(onClick = { navController.navigate(Destination.SETTINGS.route) }, modifier = Modifier.size(Size.TouchTarget)) {
                    Icon(painterResource(Destination.SETTINGS.icon), contentDescription = stringResource(R.string.nav_settings), modifier = Modifier.size(Size.IconAction))
                }
            },
        )
        NavHost(
            navController = navController,
            startDestination = Destination.DASHBOARD.route,
            modifier = Modifier.weight(Grid.Equal).padding(horizontal = Space.S16),
        ) {
            composable(Destination.DASHBOARD.route) {
                val dashboard: DashboardViewModel = viewModel { DashboardViewModel(container) }
                DashboardScreen(viewModel = dashboard)
            }
            composable(Destination.NITYANUSHTHANA.route) {
                val practice: PracticeViewModel = viewModel { PracticeViewModel(container) }
                NityanushthanaScreen(practice, onOpenGuide = { navController.navigate(Destination.SANDHYA_GUIDE.route) })
            }
            composable(Destination.PATHANA.route) {
                val practice: PracticeViewModel = viewModel { PracticeViewModel(container) }
                PathanaScreen(practice)
            }
            composable(Destination.SANDHYA_GUIDE.route) {
                val guide: SandhyaGuideViewModel = viewModel { SandhyaGuideViewModel(container) }
                SandhyaGuideScreen(guide)
            }
            composable(Destination.SETTINGS.route) {
                val settings: SettingsViewModel = viewModel { SettingsViewModel(container) }
                SettingsScreen(settings)
            }
            composable(Destination.PROGRESS.route) {
                val progress: ProgressViewModel = viewModel { ProgressViewModel(container) }
                ProgressScreen(progress)
            }
            composable(Destination.RESOURCES.route) {
                val resources: ResourcesViewModel = viewModel { ResourcesViewModel(container) }
                ResourcesScreen(resources)
            }
        }
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
            BarDestinations.forEach { destination ->
                NavigationBarItem(
                    selected = current == destination,
                    onClick = {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(painterResource(destination.icon), contentDescription = null, modifier = Modifier.size(Size.IconAction)) },
                    label = { DvijaText(stringResource(barLabel(destination)), style = MaterialTheme.typography.labelSmall, maxLines = Lines.Single) },
                )
            }
        }
    }
}

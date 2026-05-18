package com.ksp.adhdplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewKanban
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ksp.adhdplanner.data.SampleDataSeeder
import com.ksp.adhdplanner.data.preferences.PreferencesManager
import com.ksp.adhdplanner.data.preferences.ThemeMode
import com.ksp.adhdplanner.ui.components.AnimatedBottomBar
import com.ksp.adhdplanner.ui.components.BottomBarItem
import com.ksp.adhdplanner.ui.components.GlassFAB
import com.ksp.adhdplanner.ui.navigation.AppNavHost
import com.ksp.adhdplanner.ui.navigation.Destinations
import com.ksp.adhdplanner.ui.theme.ADHDPlannerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var seeder: SampleDataSeeder
    @Inject lateinit var prefs: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by prefs.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }

            ADHDPlannerTheme(darkTheme = isDark) {
                ADHDPlannerApp(
                    seeder = seeder,
                    prefs = prefs
                )
            }
        }
    }
}

@Composable
private fun ADHDPlannerApp(
    seeder: SampleDataSeeder,
    prefs: PreferencesManager
) {
    val navController = rememberNavController()
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        seeder.seedIfNeeded()
        val onboarded = prefs.onboarded.first()
        startDestination = if (onboarded) Destinations.Dashboard else Destinations.Onboarding
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Destinations.bottomBarRoutes
    val showFab = currentRoute == Destinations.Dashboard

    val items = remember {
        listOf(
            BottomBarItem(Destinations.Dashboard, "Home", Icons.Rounded.Home),
            BottomBarItem(Destinations.Focus, "Focus", Icons.Rounded.Timer),
            BottomBarItem(Destinations.Routine, "Routines", Icons.Rounded.ViewKanban),
            BottomBarItem(Destinations.Stats, "Stats", Icons.Rounded.BarChart),
            BottomBarItem(Destinations.Settings, "Settings", Icons.Rounded.Settings)
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                AnimatedBottomBar(
                    items = items,
                    selectedRoute = currentRoute ?: Destinations.Dashboard,
                    onSelect = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(Destinations.Dashboard) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showFab,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                GlassFAB(
                    onClick = { navController.navigate(Destinations.addTask(null)) },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            val dest = startDestination
            if (dest != null) {
                AppNavHost(
                    navController = navController,
                    startDestination = dest,
                    contentPadding = padding
                )
            }
        }
    }
}


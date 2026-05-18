package com.ksp.adhdplanner.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ksp.adhdplanner.ui.screens.addtask.AddTaskScreen
import com.ksp.adhdplanner.ui.screens.braindump.BrainDumpScreen
import com.ksp.adhdplanner.ui.screens.dashboard.DashboardScreen
import com.ksp.adhdplanner.ui.screens.focus.FocusScreen
import com.ksp.adhdplanner.ui.screens.onboarding.OnboardingScreen
import com.ksp.adhdplanner.ui.screens.routine.RoutineScreen
import com.ksp.adhdplanner.ui.screens.settings.SettingsScreen
import com.ksp.adhdplanner.ui.screens.stats.StatsScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String,
    contentPadding: PaddingValues
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeSlideEnter() },
        exitTransition = { fadeSlideExit() },
        popEnterTransition = { fadeSlideEnter() },
        popExitTransition = { fadeSlideExit() }
    ) {
        composable(Destinations.Onboarding) {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(Destinations.Dashboard) {
                        popUpTo(Destinations.Onboarding) { inclusive = true }
                    }
                }
            )
        }
        composable(Destinations.Dashboard) {
            DashboardScreen(
                onOpenTask = { id -> navController.navigate(Destinations.addTask(id)) },
                onOpenBrainDump = { navController.navigate(Destinations.BrainDump) },
                onOpenFocus = { navController.navigate(Destinations.Focus) },
                contentPadding = contentPadding
            )
        }
        composable(
            route = Destinations.AddTask,
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "-1" })
        ) {
            AddTaskScreen(onBack = { navController.popBackStack() })
        }
        composable(Destinations.BrainDump) {
            BrainDumpScreen(onBack = { navController.popBackStack() })
        }
        composable(Destinations.Focus) {
            FocusScreen(contentPadding = contentPadding)
        }
        composable(Destinations.Routine) {
            RoutineScreen(contentPadding = contentPadding)
        }
        composable(Destinations.Stats) {
            StatsScreen(contentPadding = contentPadding)
        }
        composable(Destinations.Settings) {
            SettingsScreen(contentPadding = contentPadding)
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.fadeSlideEnter(): EnterTransition =
    fadeIn(animationSpec = tween(220)) +
        slideIntoContainer(
            AnimatedContentTransitionScope.SlideDirection.Left,
            animationSpec = tween(260)
        )

private fun AnimatedContentTransitionScope<NavBackStackEntry>.fadeSlideExit(): ExitTransition =
    fadeOut(animationSpec = tween(180)) +
        slideOutOfContainer(
            AnimatedContentTransitionScope.SlideDirection.Left,
            animationSpec = tween(220)
        )

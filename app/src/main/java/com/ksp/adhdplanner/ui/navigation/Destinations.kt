package com.ksp.adhdplanner.ui.navigation

object Destinations {
    const val Onboarding = "onboarding"
    const val Dashboard = "dashboard"
    const val AddTask = "addTask?id={id}"
    const val BrainDump = "brainDump"
    const val Focus = "focus"
    const val Routine = "routine"
    const val Stats = "stats"
    const val Settings = "settings"

    fun addTask(id: Long? = null) = "addTask?id=${id ?: -1L}"

    val bottomBarRoutes = setOf(Dashboard, Focus, Routine, Stats, Settings)
}

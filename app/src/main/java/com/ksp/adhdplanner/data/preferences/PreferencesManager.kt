package com.ksp.adhdplanner.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val Context.dataStore by preferencesDataStore(name = "adhd_prefs")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val ANIMATIONS = booleanPreferencesKey("animations")
        val NOTIFICATIONS = booleanPreferencesKey("notifications")
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val SEEDED = booleanPreferencesKey("seeded")
        val USER_NAME = stringPreferencesKey("user_name")
        val POMODORO_MINUTES = intPreferencesKey("pomodoro_minutes")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map {
        runCatching { ThemeMode.valueOf(it[Keys.THEME] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }
    val animationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.ANIMATIONS] ?: true }
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.NOTIFICATIONS] ?: true }
    val onboarded: Flow<Boolean> = context.dataStore.data.map { it[Keys.ONBOARDED] ?: false }
    val seeded: Flow<Boolean> = context.dataStore.data.map { it[Keys.SEEDED] ?: false }
    val userName: Flow<String> = context.dataStore.data.map { it[Keys.USER_NAME] ?: "Friend" }
    val pomodoroMinutes: Flow<Int> = context.dataStore.data.map { it[Keys.POMODORO_MINUTES] ?: 25 }

    suspend fun setTheme(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.name }
    }
    suspend fun setAnimations(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ANIMATIONS] = enabled }
    }
    suspend fun setNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }
    suspend fun setOnboarded(value: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDED] = value }
    }
    suspend fun setSeeded(value: Boolean) {
        context.dataStore.edit { it[Keys.SEEDED] = value }
    }
    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name }
    }
    suspend fun setPomodoroMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.POMODORO_MINUTES] = minutes }
    }
}

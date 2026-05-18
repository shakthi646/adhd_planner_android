package com.ksp.adhdplanner.ui.screens.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.adhdplanner.data.backup.BackupService
import com.ksp.adhdplanner.data.preferences.PreferencesManager
import com.ksp.adhdplanner.data.preferences.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val animationsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val userName: String = "Friend"
)

sealed interface BackupMessage {
    data class ExportDone(val items: Int) : BackupMessage
    data class ImportDone(val tasks: Int, val routines: Int, val sessions: Int) : BackupMessage
    data class Error(val text: String) : BackupMessage
}

data class BackupUiState(
    val busy: Boolean = false,
    val message: BackupMessage? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: PreferencesManager,
    private val backupService: BackupService
) : ViewModel() {

    val state: StateFlow<SettingsState> = combine(
        prefs.themeMode,
        prefs.animationsEnabled,
        prefs.notificationsEnabled,
        prefs.userName
    ) { theme, anim, notif, name ->
        SettingsState(theme, anim, notif, name)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsState())

    private val _backup = MutableStateFlow(BackupUiState())
    val backup: StateFlow<BackupUiState> = _backup.asStateFlow()

    fun setTheme(theme: ThemeMode) = viewModelScope.launch { prefs.setTheme(theme) }
    fun setAnimations(enabled: Boolean) = viewModelScope.launch { prefs.setAnimations(enabled) }
    fun setNotifications(enabled: Boolean) = viewModelScope.launch { prefs.setNotifications(enabled) }
    fun setUserName(name: String) = viewModelScope.launch { prefs.setUserName(name) }

    fun exportTo(uri: Uri) = viewModelScope.launch {
        _backup.update { it.copy(busy = true, message = null) }
        val result = backupService.export(uri)
        _backup.update {
            it.copy(
                busy = false,
                message = result.fold(
                    onSuccess = { count -> BackupMessage.ExportDone(count) },
                    onFailure = { e -> BackupMessage.Error(e.message ?: "Export failed") }
                )
            )
        }
    }

    fun importFrom(uri: Uri) = viewModelScope.launch {
        _backup.update { it.copy(busy = true, message = null) }
        val result = backupService.import(uri)
        _backup.update {
            it.copy(
                busy = false,
                message = result.fold(
                    onSuccess = { summary ->
                        BackupMessage.ImportDone(summary.tasks, summary.routines, summary.focusSessions)
                    },
                    onFailure = { e -> BackupMessage.Error(e.message ?: "Import failed") }
                )
            )
        }
    }

    fun consumeMessage() = _backup.update { it.copy(message = null) }
}

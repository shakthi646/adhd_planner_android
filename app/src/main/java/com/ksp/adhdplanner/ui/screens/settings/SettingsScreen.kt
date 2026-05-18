package com.ksp.adhdplanner.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ksp.adhdplanner.data.preferences.ThemeMode
import com.ksp.adhdplanner.ui.components.AnimatedToggle
import com.ksp.adhdplanner.ui.theme.Dimens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val backupState by viewModel.backup.collectAsStateWithLifecycle()
    var nameInput by remember { mutableStateOf(state.userName) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.userName) {
        nameInput = state.userName
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(viewModel::exportTo) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::importFrom) }

    LaunchedEffect(backupState.message) {
        val msg = backupState.message ?: return@LaunchedEffect
        val text = when (msg) {
            is BackupMessage.ExportDone -> "Exported \u2713  (${msg.items} items)"
            is BackupMessage.ImportDone ->
                "Restored \u2713  ${msg.tasks} tasks, ${msg.routines} routines, ${msg.sessions} sessions"
            is BackupMessage.Error -> msg.text
        }
        snackbarHostState.showSnackbar(text)
        viewModel.consumeMessage()
    }

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Dimens.SpaceL, end = Dimens.SpaceL,
            top = Dimens.Space2XL,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL)
    ) {
        item {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Make it yours.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(Dimens.CornerM),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(Dimens.SpaceL)) {
                    Text(
                        text = "Your name",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.size(Dimens.SpaceS))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            viewModel.setUserName(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }
        item { SectionTitle("Appearance") }
        item {
            Card {
                ThemeRow(
                    selected = state.theme,
                    onSelect = viewModel::setTheme
                )
                Divider()
                ToggleRow(
                    icon = Icons.Rounded.Animation,
                    title = "Animations",
                    subtitle = "Smooth transitions across the app",
                    checked = state.animationsEnabled,
                    onCheckedChange = viewModel::setAnimations
                )
            }
        }
        item { SectionTitle("Reminders") }
        item {
            Card {
                ToggleRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Notifications",
                    subtitle = "Gentle nudges for tasks & routines",
                    checked = state.notificationsEnabled,
                    onCheckedChange = viewModel::setNotifications
                )
            }
        }
        item { SectionTitle("Data & privacy") }
        item {
            Card {
                ActionRow(
                    icon = Icons.Rounded.Backup,
                    title = "Backup to file",
                    subtitle = "Save all tasks, routines & sessions as JSON",
                    enabled = !backupState.busy,
                    trailing = { if (backupState.busy) BusyDot() },
                    onClick = {
                        val fileName = "adhd-planner-backup-${
                            SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault()).format(Date())
                        }.json"
                        exportLauncher.launch(fileName)
                    }
                )
                Divider()
                ActionRow(
                    icon = Icons.Rounded.RestartAlt,
                    title = "Restore from file",
                    subtitle = "Replace local data with a backup",
                    enabled = !backupState.busy,
                    trailing = { if (backupState.busy) BusyDot() },
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) }
                )
                Divider()
                ActionRow(
                    icon = Icons.Rounded.Lock,
                    title = "App lock",
                    subtitle = "PIN-protected entry — coming soon",
                    onClick = { }
                )
            }
        }
        item {
            Spacer(Modifier.height(Dimens.SpaceM))
            Text(
                text = "Made with calm \u2728",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                fontWeight = FontWeight.Medium
            )
        }
    }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = contentPadding.calculateBottomPadding() + 96.dp)
        ) { data ->
            Snackbar(
                shape = RoundedCornerShape(Dimens.CornerM),
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface
            ) { Text(data.visuals.message) }
        }
    }
}

@Composable
private fun BusyDot() {
    CircularProgressIndicator(
        modifier = Modifier.size(18.dp),
        strokeWidth = 2.dp,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SectionTitle(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
    )
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(Dimens.CornerM),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column { content() }
    }
}

@Composable
private fun Divider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
private fun ThemeRow(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(Dimens.SpaceL),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.DarkMode,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.size(Dimens.SpaceM))
        Column(modifier = Modifier.weight(1f)) {
            Text("Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = "System, Light or Dark",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.SpaceL).padding(bottom = Dimens.SpaceL),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS)
    ) {
        ThemePill("System", Icons.Rounded.PhoneAndroid, selected == ThemeMode.SYSTEM) { onSelect(ThemeMode.SYSTEM) }
        ThemePill("Light", Icons.Rounded.LightMode, selected == ThemeMode.LIGHT) { onSelect(ThemeMode.LIGHT) }
        ThemePill("Dark", Icons.Rounded.DarkMode, selected == ThemeMode.DARK) { onSelect(ThemeMode.DARK) }
    }
}

@Composable
private fun ThemePill(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(6.dp))
        Text(label, color = fg, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(Dimens.SpaceL),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.size(Dimens.SpaceM))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AnimatedToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    trailing: @Composable (() -> Unit)? = null
) {
    val alpha = if (enabled) 1f else 0.5f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onClick() }
            .padding(Dimens.SpaceL),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = alpha),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.size(Dimens.SpaceM))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)
            )
        }
        trailing?.invoke()
    }
}

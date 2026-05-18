package com.ksp.adhdplanner.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.ksp.adhdplanner.data.local.entity.TaskEntity
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ksp.adhdplanner.ui.components.AnimatedProgressRing
import com.ksp.adhdplanner.ui.components.EmptyState
import com.ksp.adhdplanner.ui.components.GradientCard
import com.ksp.adhdplanner.ui.components.SectionHeader
import com.ksp.adhdplanner.ui.components.SwipeableTaskItem
import com.ksp.adhdplanner.ui.theme.Dimens
import com.ksp.adhdplanner.ui.theme.GradientLavender
import com.ksp.adhdplanner.ui.theme.GradientSunset
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onOpenTask: (Long) -> Unit,
    onOpenBrainDump: () -> Unit,
    onOpenFocus: () -> Unit,
    contentPadding: PaddingValues,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val now = System.currentTimeMillis()
    val pendingTasks = state.tasks.filter {
        !it.completed && (it.snoozedUntil == null || it.snoozedUntil <= now)
    }
    val snoozedTasks = state.tasks.filter {
        !it.completed && it.snoozedUntil != null && it.snoozedUntil > now
    }
    val completedToday = state.tasks.filter { it.completed && isToday(it.completedAt) }

    var sheetTask by remember { mutableStateOf<TaskEntity?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Dimens.SpaceL,
            end = Dimens.SpaceL,
            top = Dimens.Space2XL,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL)
    ) {
        item { GreetingHeader(state.userName) }
        item {
            ProgressHeroCard(
                progress = state.todayProgress,
                completed = state.todayCompleted,
                total = state.todayTotal,
                streak = state.streak
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
                QuickActionTile(
                    title = "Brain Dump",
                    subtitle = "1-tap thoughts",
                    brush = GradientSunset.brush(),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenBrainDump
                )
                QuickActionTile(
                    title = "Focus",
                    subtitle = "Start timer",
                    brush = GradientLavender.brush(),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenFocus
                )
            }
        }
        item {
            SectionHeader(
                title = "Today's focus",
                actionLabel = if (pendingTasks.isNotEmpty()) "${pendingTasks.size} left" else null,
                onActionClick = { }
            )
        }
        if (pendingTasks.isEmpty()) {
            item {
                EmptyState(
                    title = "All clear ✨",
                    subtitle = "Add a task to get gently moving.",
                    emoji = "\uD83C\uDF89"
                )
            }
        } else {
            items(pendingTasks, key = { it.id }) { task ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(220)) + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically()
                ) {
                    SwipeableTaskItem(
                        task = task,
                        onToggle = { viewModel.toggleComplete(task) },
                        onLongClick = { sheetTask = task },
                        onSnooze = { viewModel.snooze(task) }
                    )
                }
            }
        }
        if (snoozedTasks.isNotEmpty()) {
            item {
                SectionHeader(title = "Snoozed", actionLabel = "${snoozedTasks.size}")
            }
            items(snoozedTasks, key = { "snoozed-${it.id}" }) { task ->
                SnoozedTaskRow(
                    task = task,
                    onWake = { viewModel.wake(task) },
                    onLongClick = { sheetTask = task }
                )
            }
        }
        if (completedToday.isNotEmpty()) {
            item {
                SectionHeader(title = "Done today", actionLabel = "${completedToday.size}")
            }
            items(completedToday, key = { it.id }) { task ->
                SwipeableTaskItem(
                    task = task,
                    onToggle = { viewModel.toggleComplete(task) },
                    onLongClick = { sheetTask = task },
                    onSnooze = { viewModel.snooze(task) }
                )
            }
        }
    }

    val current = sheetTask
    if (current != null) {
        TaskActionSheet(
            task = current,
            sheetState = sheetState,
            onDismiss = { sheetTask = null },
            onEdit = {
                val id = current.id
                scope.launch {
                    sheetState.hide()
                    sheetTask = null
                    onOpenTask(id)
                }
            },
            onToggle = {
                viewModel.toggleComplete(current)
                scope.launch { sheetState.hide(); sheetTask = null }
            },
            onSnoozeHour = {
                viewModel.snooze(current, hours = 1)
                scope.launch { sheetState.hide(); sheetTask = null }
            },
            onSnoozeTomorrow = {
                viewModel.snoozeUntilTomorrow(current)
                scope.launch { sheetState.hide(); sheetTask = null }
            },
            onDelete = {
                viewModel.delete(current)
                scope.launch { sheetState.hide(); sheetTask = null }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskActionSheet(
    task: TaskEntity,
    sheetState: androidx.compose.material3.SheetState,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onSnoozeHour: () -> Unit,
    onSnoozeTomorrow: () -> Unit,
    onDelete: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dimens.SpaceL)
        ) {
            Column(modifier = Modifier.padding(horizontal = Dimens.SpaceL, vertical = Dimens.SpaceS)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${task.category.emoji} ${task.category.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(Dimens.SpaceS))
            SheetAction(
                icon = Icons.Rounded.Edit,
                label = "Edit task",
                subtitle = "Change title, priority, schedule",
                onClick = onEdit
            )
            SheetAction(
                icon = if (task.completed) Icons.Rounded.Replay else Icons.Rounded.Check,
                label = if (task.completed) "Mark as incomplete" else "Mark as complete",
                subtitle = if (task.completed) "Send back to today" else "Celebrate the win",
                onClick = onToggle
            )
            if (!task.completed) {
                SheetAction(
                    icon = Icons.Rounded.Bedtime,
                    label = "Snooze 1 hour",
                    subtitle = "Hide it until later today",
                    onClick = onSnoozeHour
                )
                SheetAction(
                    icon = Icons.Rounded.WbSunny,
                    label = "Snooze until tomorrow",
                    subtitle = "Picks back up at 9:00 AM",
                    onClick = onSnoozeTomorrow
                )
            }
            SheetAction(
                icon = Icons.Rounded.Delete,
                label = "Delete task",
                subtitle = "This can't be undone",
                onClick = onDelete,
                destructive = true
            )
        }
    }
}

@Composable
private fun SheetAction(
    icon: ImageVector,
    label: String,
    subtitle: String,
    onClick: () -> Unit,
    destructive: Boolean = false
) {
    val accent = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val textColor = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = Dimens.SpaceL, vertical = Dimens.SpaceM),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (destructive) 0.12f else 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GreetingHeader(name: String) {
    val (greeting, emoji) = greetingFor(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(8.dp))
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ProgressHeroCard(
    progress: Float,
    completed: Int,
    total: Int,
    streak: Int
) {
    GradientCard(
        brush = Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.tertiaryContainer
            )
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedProgressRing(progress = progress, size = 120.dp, strokeWidth = 12.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$completed/$total",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(Dimens.SpaceL))
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXS)) {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = encouragingLine(progress),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                StreakPill(streak = streak)
            }
        }
    }
}

@Composable
private fun StreakPill(streak: Int) {
    val transition = rememberInfiniteTransition(label = "fire")
    val pulse by transition.animateFloat(
        initialValue = 0.92f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp).scale(pulse)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (streak > 0) "$streak day streak" else "Start a streak",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(108.dp)
            .clip(RoundedCornerShape(Dimens.CornerM))
            .background(brush)
            .clickable { onClick() }
            .padding(Dimens.SpaceL)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.25f))
        )
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

private fun greetingFor(hour: Int): Pair<String, String> = when (hour) {
    in 5..11 -> "Good morning," to "\u2600\uFE0F"
    in 12..16 -> "Good afternoon," to "\uD83C\uDF24\uFE0F"
    in 17..20 -> "Good evening," to "\uD83C\uDF06"
    else -> "Hello," to "\uD83C\uDF19"
}

private fun encouragingLine(progress: Float): String = when {
    progress >= 1f -> "Day cleared. Beautiful work."
    progress >= 0.66f -> "Almost there — keep going."
    progress >= 0.33f -> "Solid start. One more?"
    else -> "Tiny step? Big momentum."
}

private fun isToday(t: Long?): Boolean {
    if (t == null) return false
    val now = Calendar.getInstance()
    val dayOfYear = now.get(Calendar.DAY_OF_YEAR)
    val year = now.get(Calendar.YEAR)
    val that = Calendar.getInstance().apply { timeInMillis = t }
    return that.get(Calendar.DAY_OF_YEAR) == dayOfYear && that.get(Calendar.YEAR) == year
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SnoozedTaskRow(
    task: TaskEntity,
    onWake: () -> Unit,
    onLongClick: () -> Unit
) {
    val until = task.snoozedUntil ?: return
    val label = remember(until) { formatSnoozeLabel(until) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CornerM))
            .combinedClickable(onClick = { }, onLongClick = onLongClick),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(Dimens.CornerM)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpaceL, vertical = Dimens.SpaceM),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Bedtime,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onWake() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Replay,
                        contentDescription = "Wake",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Wake",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun formatSnoozeLabel(until: Long): String {
    val now = System.currentTimeMillis()
    val diff = until - now
    if (diff <= 0L) return "Ready"
    val sameDay = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.DAY_OF_YEAR) ==
        Calendar.getInstance().apply { timeInMillis = until }.get(Calendar.DAY_OF_YEAR)
    val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(until))
    val dayFmt = SimpleDateFormat("EEE", Locale.getDefault()).format(Date(until))
    val minutes = (diff / 60_000L).toInt()
    val relative = when {
        minutes < 60 -> "in ${minutes.coerceAtLeast(1)} min"
        minutes < 60 * 24 -> "in ${minutes / 60}h"
        else -> "in ${minutes / 60 / 24}d"
    }
    return if (sameDay) "Snoozed \u2022 wakes at $timeFmt ($relative)"
    else "Snoozed \u2022 wakes $dayFmt $timeFmt"
}

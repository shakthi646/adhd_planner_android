package com.ksp.adhdplanner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.ksp.adhdplanner.data.local.entity.TaskEntity
import com.ksp.adhdplanner.domain.model.Priority
import com.ksp.adhdplanner.ui.theme.Dimens
import com.ksp.adhdplanner.ui.theme.PriorityHigh
import com.ksp.adhdplanner.ui.theme.PriorityLow
import com.ksp.adhdplanner.ui.theme.PriorityMedium

@Composable
fun SwipeableTaskItem(
    task: TaskEntity,
    onToggle: () -> Unit,
    onLongClick: () -> Unit,
    onSnooze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = rememberSwipeToDismissBoxState(
        positionalThreshold = { distance -> distance * 0.45f }
    )

    LaunchedEffect(state.currentValue) {
        when (state.currentValue) {
            SwipeToDismissBoxValue.EndToStart -> {
                onSnooze()
                state.reset()
            }
            SwipeToDismissBoxValue.StartToEnd -> {
                onToggle()
                state.reset()
            }
            SwipeToDismissBoxValue.Settled -> Unit
        }
    }

    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = {
            val direction = state.dismissDirection
            val color = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.tertiary
                SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.secondary
                else -> Color.Transparent
            }
            val alignment = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                else -> Alignment.Center
            }
            val icon = when (direction) {
                SwipeToDismissBoxValue.EndToStart -> Icons.Rounded.Bedtime
                else -> Icons.Rounded.Check
            }
            val label = when (direction) {
                SwipeToDismissBoxValue.EndToStart -> "Snooze"
                SwipeToDismissBoxValue.StartToEnd -> if (task.completed) "Undo" else "Done"
                else -> ""
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(Dimens.CornerM))
                    .background(color)
                    .padding(horizontal = Dimens.Space2XL),
                contentAlignment = alignment
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = label, tint = Color.White)
                    Spacer(Modifier.width(Dimens.SpaceS))
                    Text(label, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) {
        TaskItemCard(task = task, onToggle = onToggle, onLongClick = onLongClick)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskItemCard(
    task: TaskEntity,
    onToggle: () -> Unit,
    onLongClick: () -> Unit
) {
    val priorityColor = when (task.priority) {
        Priority.HIGH -> PriorityHigh
        Priority.MEDIUM -> PriorityMedium
        Priority.LOW -> PriorityLow
    }
    val completedAlpha by animateFloatAsState(
        targetValue = if (task.completed) 0.55f else 1f,
        animationSpec = tween(220), label = "alpha"
    )
    val borderColor by animateColorAsState(
        targetValue = if (task.completed) MaterialTheme.colorScheme.tertiary
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(220), label = "border"
    )
    val elevation by animateDpAsState(
        targetValue = if (task.completed) 0.dp else Dimens.ElevationCard,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow), label = "elev"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .shadow(elevation, RoundedCornerShape(Dimens.CornerM), clip = false)
            .clip(RoundedCornerShape(Dimens.CornerM))
            .border(1.dp, borderColor, RoundedCornerShape(Dimens.CornerM))
            .combinedClickable(onClick = onToggle, onLongClick = onLongClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(Dimens.CornerM)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpaceL, vertical = Dimens.SpaceM)
                .wrapContentHeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)
        ) {
            CheckBubble(checked = task.completed, color = priorityColor, onClick = onToggle)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = completedAlpha)
                )
                if (!task.notes.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryChip(label = task.category.label, emoji = task.category.emoji)
                    if (task.dueAt != null) {
                        TimeChip(time = task.dueAt)
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckBubble(
    checked: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    val target by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.tertiary else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMedium), label = "bubble"
    )
    val borderTarget by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.tertiary else color,
        animationSpec = tween(180), label = "bubbleBorder"
    )
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(target)
            .border(2.dp, borderTarget, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CategoryChip(label: String, emoji: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = "$emoji $label",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun TimeChip(time: Long) {
    val fmt = remember(time) {
        java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(java.util.Date(time))
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = fmt,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

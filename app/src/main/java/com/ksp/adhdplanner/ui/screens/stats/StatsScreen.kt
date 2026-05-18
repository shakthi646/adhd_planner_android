package com.ksp.adhdplanner.ui.screens.stats

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ksp.adhdplanner.ui.components.StatCard
import com.ksp.adhdplanner.ui.theme.Dimens
import com.ksp.adhdplanner.ui.theme.PriorityHigh
import com.ksp.adhdplanner.ui.theme.PriorityLow
import com.ksp.adhdplanner.ui.theme.PriorityMedium

@Composable
fun StatsScreen(
    contentPadding: PaddingValues,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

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
                    text = "Stats",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Quiet pride, big picture.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
                StatCard(
                    label = "Done all-time",
                    value = state.totalCompleted.toString(),
                    icon = Icons.Rounded.CheckCircle,
                    tint = PriorityLow,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Pending",
                    value = state.pendingCount.toString(),
                    icon = Icons.Rounded.PendingActions,
                    tint = PriorityMedium,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
                StatCard(
                    label = "Focus this week",
                    value = "${state.focusMinutesThisWeek}m",
                    icon = Icons.Rounded.AccessTime,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Best streak",
                    value = state.maxStreak.toString(),
                    icon = Icons.Rounded.LocalFireDepartment,
                    tint = PriorityHigh,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Text(
                text = "Weekly completions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = Dimens.SpaceL, bottom = Dimens.SpaceS)
            )
        }
        item { WeeklyBarChart(bars = state.weekBars) }
    }
}

@Composable
private fun WeeklyBarChart(bars: List<DayBar>) {
    val max = (bars.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CornerM),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(Dimens.SpaceL),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Bottom
        ) {
            bars.forEach { bar ->
                BarColumn(bar = bar, max = max, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BarColumn(bar: DayBar, max: Int, modifier: Modifier = Modifier) {
    val targetFraction = (bar.count.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "bar"
    )
    val gradient = Brush.verticalGradient(
        listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.primary)
    )

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = bar.count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.size(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((140 * animated).dp.coerceAtLeast(6.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .background(gradient)
            )
        }
        Spacer(Modifier.size(6.dp))
        Text(
            text = bar.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

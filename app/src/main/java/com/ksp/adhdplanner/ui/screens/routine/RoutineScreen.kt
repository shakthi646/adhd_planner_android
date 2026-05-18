package com.ksp.adhdplanner.ui.screens.routine

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ksp.adhdplanner.data.local.dao.RoutineWithSteps
import com.ksp.adhdplanner.data.local.entity.RoutineEntity
import com.ksp.adhdplanner.data.local.entity.RoutineStepEntity
import com.ksp.adhdplanner.domain.model.RoutineType
import com.ksp.adhdplanner.ui.components.AnimatedProgressRing
import com.ksp.adhdplanner.ui.components.EmptyState
import com.ksp.adhdplanner.ui.theme.Dimens
import com.ksp.adhdplanner.ui.theme.GradientLavender
import com.ksp.adhdplanner.ui.theme.GradientNight
import com.ksp.adhdplanner.ui.theme.GradientSunset
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun RoutineScreen(
    contentPadding: PaddingValues,
    viewModel: RoutineViewModel = hiltViewModel()
) {
    val routines by viewModel.routines.collectAsStateWithLifecycle()

    var editorOpen by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<RoutineWithSteps?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Routines",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Small wins, every day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AddRoutinePill {
                    editorTarget = null
                    editorOpen = true
                }
            }
        }
        if (routines.isEmpty()) {
            item {
                EmptyState(
                    title = "Start your first routine",
                    subtitle = "Anchor your day with simple steps.",
                    emoji = "\uD83C\uDF1E"
                )
            }
        } else {
            items(routines, key = { it.routine.id }) { rws ->
                RoutineCard(
                    data = rws,
                    onToggleStep = { step -> viewModel.toggleStep(step, rws.routine, rws.steps) },
                    onLongPress = {
                        editorTarget = rws
                        editorOpen = true
                    }
                )
            }
        }
    }

    if (editorOpen) {
        RoutineEditorSheet(
            existing = editorTarget,
            sheetState = sheetState,
            onDismiss = {
                scope.launch { sheetState.hide() }
                editorOpen = false
                editorTarget = null
            },
            onSave = { name, type, steps ->
                viewModel.saveRoutineWithSteps(editorTarget?.routine, name, type, steps)
                scope.launch { sheetState.hide() }
                editorOpen = false
                editorTarget = null
            },
            onDelete = {
                editorTarget?.routine?.let(viewModel::deleteRoutine)
                scope.launch { sheetState.hide() }
                editorOpen = false
                editorTarget = null
            }
        )
    }
}

@Composable
private fun AddRoutinePill(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = "Add routine",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = "New",
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RoutineCard(
    data: RoutineWithSteps,
    onToggleStep: (RoutineStepEntity) -> Unit,
    onLongPress: () -> Unit
) {
    val sortedSteps = data.steps.sortedBy { it.orderIndex }
    val completed = sortedSteps.count { it.completedToday }
    val progress = if (sortedSteps.isEmpty()) 0f else completed.toFloat() / sortedSteps.size

    val gradient = when (data.routine.type) {
        RoutineType.MORNING -> GradientSunset.brush()
        RoutineType.EVENING -> GradientNight.brush()
        RoutineType.CUSTOM -> GradientLavender.brush()
    }

    Surface(
        shape = RoundedCornerShape(Dimens.CornerL),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = { }, onLongClick = onLongPress)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradient)
                    .padding(Dimens.SpaceL)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedProgressRing(
                        progress = progress,
                        size = 72.dp,
                        strokeWidth = 8.dp,
                        gradient = Brush.linearGradient(listOf(Color.White, Color.White.copy(alpha = 0.6f))),
                        trackColor = Color.White.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.size(Dimens.SpaceL))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${data.routine.type.emoji} ${data.routine.name}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(4.dp))
                            Text(
                                text = if (data.routine.streak > 0) "${data.routine.streak} day streak" else "Build a streak today",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.95f)
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.padding(Dimens.SpaceL),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceS)
            ) {
                if (sortedSteps.isEmpty()) {
                    Text(
                        text = "Long-press to add steps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    sortedSteps.forEach { step ->
                        StepRow(step = step, onToggle = { onToggleStep(step) })
                    }
                }
            }
        }
    }
}

@Composable
private fun StepRow(step: RoutineStepEntity, onToggle: () -> Unit) {
    val bg by animateColorAsState(
        targetValue = if (step.completedToday) MaterialTheme.colorScheme.tertiaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(220), label = "stepBg"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CornerS))
            .background(bg)
            .clickable { onToggle() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepBubble(checked = step.completedToday)
        Spacer(Modifier.size(Dimens.SpaceM))
        Text(
            text = step.title,
            style = MaterialTheme.typography.bodyLarge,
            textDecoration = if (step.completedToday) TextDecoration.LineThrough else null,
            color = if (step.completedToday) MaterialTheme.colorScheme.onTertiaryContainer
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun StepBubble(checked: Boolean) {
    val color by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.tertiary else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMedium), label = "bubble"
    )
    val border by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.tertiary
        else MaterialTheme.colorScheme.outline,
        animationSpec = tween(200), label = "border"
    )
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, border, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoutineEditorSheet(
    existing: RoutineWithSteps?,
    sheetState: androidx.compose.material3.SheetState,
    onDismiss: () -> Unit,
    onSave: (name: String, type: RoutineType, stepTitles: List<String>) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember(existing) { mutableStateOf(existing?.routine?.name.orEmpty()) }
    var type by remember(existing) { mutableStateOf(existing?.routine?.type ?: RoutineType.MORNING) }
    val steps = remember(existing) {
        mutableStateListOf<String>().apply {
            existing?.steps?.sortedBy { it.orderIndex }?.forEach { add(it.title) }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpaceL)
                .padding(bottom = Dimens.Space2XL),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM)
        ) {
            Text(
                text = if (existing == null) "New routine" else "Edit routine",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Text(
                text = "Type",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS)) {
                RoutineType.values().forEach { rt ->
                    TypePill(label = rt.label, emoji = rt.emoji, selected = type == rt) { type = rt }
                }
            }

            Text(
                text = "Steps",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            steps.forEachIndexed { index, title ->
                StepEditRow(
                    value = title,
                    onChange = { steps[index] = it },
                    onRemove = { steps.removeAt(index) }
                )
            }
            OutlinedButton(
                onClick = { steps.add("") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("Add step")
            }

            Spacer(Modifier.height(Dimens.SpaceS))
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
                if (existing != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Delete")
                    }
                }
                Button(
                    onClick = { onSave(name, type, steps.toList()) },
                    enabled = name.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (existing == null) "Create" else "Save")
                }
            }
        }
    }
}

@Composable
private fun TypePill(label: String, emoji: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji)
        Spacer(Modifier.size(6.dp))
        Text(label, color = fg, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun StepEditRow(value: String, onChange: (String) -> Unit, onRemove: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text("e.g. Stretch for 2 min") },
            singleLine = true,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { onRemove() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Remove step",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

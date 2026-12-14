package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TodoTaskEntity
import com.example.model.GlassThemePreset
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSheenTop
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LiveWidgetPreviewCard(
    theme: GlassThemePreset,
    tasks: List<TodoTaskEntity>,
    isMinimized: Boolean,
    showCompletedInWidget: Boolean,
    onToggleMinimized: () -> Unit,
    onToggleTask: (Long) -> Unit,
    onEditTask: (Long) -> Unit,
    onQuickAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedBorder by animateColorAsState(
        targetValue = theme.borderColor,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "preview_border",
    )
    val animatedAccent by animateColorAsState(
        targetValue = theme.accentColor,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "preview_accent",
    )
    val animatedFill by animateColorAsState(
        targetValue = theme.glassFillColor,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "preview_fill",
    )

    val activeCount = tasks.count { !it.isCompleted }
    val previewTasks = if (showCompletedInWidget) tasks else tasks.filter { !it.isCompleted }
    val shape = RoundedCornerShape(24.dp)

    if (isMinimized) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMediumLow,
                    )
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (previewTasks.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(animatedFill)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    animatedAccent.copy(alpha = 0.14f),
                                    Color.Transparent,
                                )
                            )
                        )
                        .border(width = 1.5.dp, color = animatedBorder, shape = shape)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(24.dp)
                            .clip(CircleShape)
                            .background(animatedAccent),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    ) {
                        Text(
                            text = "No tasks yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "TAP + TO ADD",
                            style = MaterialTheme.typography.labelSmall,
                            color = animatedAccent,
                            maxLines = 1,
                        )
                    }
                    PreviewActionButtons(
                        isMinimized = true,
                        animatedAccent = animatedAccent,
                        onToggleMinimized = onToggleMinimized,
                        onQuickAddClick = onQuickAddClick,
                    )
                }
            } else {
                previewTasks.take(3).forEachIndexed { index, task ->
                    key(task.id) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(animatedFill)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            animatedAccent.copy(alpha = 0.14f),
                                            Color.Transparent,
                                        )
                                    )
                                )
                                .border(width = 1.5.dp, color = animatedBorder, shape = shape)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable { onToggleTask(task.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                AnimatedGlassCheckbox(
                                    checked = task.isCompleted,
                                    accentColor = animatedAccent,
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = if (task.isCompleted) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    }
                                ),
                                color = if (task.isCompleted) TextMuted else TextPrimary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onEditTask(task.id) }
                                    .horizontalScroll(rememberScrollState())
                                    .padding(start = 2.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                            )
                            if (index == 0) {
                                PreviewActionButtons(
                                    isMinimized = true,
                                    animatedAccent = animatedAccent,
                                    onToggleMinimized = onToggleMinimized,
                                    onQuickAddClick = onQuickAddClick,
                                )
                            }
                        }
                    }
                }
                if (previewTasks.size > 3) {
                    Text(
                        text = "+${previewTasks.size - 3} more stacked bars on home screen",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(animatedFill)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        animatedAccent.copy(alpha = 0.14f),
                        Color.Transparent,
                    )
                )
            )
            .border(width = 1.5.dp, color = animatedBorder, shape = shape)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow,
                )
            )
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        // Productive Preview Header Bar (matches expanded widget)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x14FFFFFF))
                    .border(0.75.dp, animatedBorder.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onQuickAddClick)
                    .padding(horizontal = 12.dp)
                    .testTag("preview_quick_add_button"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_add_task),
                    tint = animatedAccent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add a task…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (activeCount == 0) "ALL CLEAR" else "$activeCount LEFT",
                    style = MaterialTheme.typography.labelSmall,
                    color = animatedAccent,
                    maxLines = 1,
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleMinimized)
                    .testTag("preview_minimize_toggle"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color(0x1CFFFFFF))
                        .border(0.75.dp, Color(0x28FFFFFF), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ExpandLess,
                        contentDescription = stringResource(R.string.cd_minimize_widget),
                        tint = TextPrimary,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        // Expanded Widget Body
        Column(modifier = Modifier.padding(top = 14.dp)) {
            if (previewTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x12FFFFFF))
                        .border(0.75.dp, Color(0x1FFFFFFF), RoundedCornerShape(14.dp))
                        .clickable(onClick = onQuickAddClick)
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                        Text(
                            text = "Tap + to add your first home screen note",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        previewTasks.take(3).forEach { task ->
                            key(task.id) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0x12FFFFFF))
                                        .border(0.75.dp, Color(0x1FFFFFFF), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .clickable { onToggleTask(task.id) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        AnimatedGlassCheckbox(
                                            checked = task.isCompleted,
                                            accentColor = animatedAccent,
                                        )
                                    }
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (task.isCompleted) {
                                                TextDecoration.LineThrough
                                            } else {
                                                TextDecoration.None
                                            }
                                        ),
                                        color = if (task.isCompleted) TextMuted else TextPrimary,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onEditTask(task.id) }
                                            .horizontalScroll(rememberScrollState())
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                    )
                                }
                            }
                        }
                        if (previewTasks.size > 3) {
                            Text(
                                text = "+${previewTasks.size - 3} more scrollable on home screen",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.padding(start = 6.dp, top = 2.dp),
                            )
                        }
                }
            }
        }
    }
}

@Composable
private fun PreviewActionButtons(
    isMinimized: Boolean,
    animatedAccent: Color,
    onToggleMinimized: () -> Unit,
    onQuickAddClick: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleMinimized)
                .testTag("preview_minimize_toggle"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0x1CFFFFFF))
                    .border(0.75.dp, Color(0x28FFFFFF), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isMinimized) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                    contentDescription = stringResource(
                        if (isMinimized) R.string.cd_maximize_widget else R.string.cd_minimize_widget
                    ),
                    tint = TextPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onQuickAddClick)
                .testTag("preview_quick_add_button"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(animatedAccent.copy(alpha = 0.18f))
                    .border(0.75.dp, animatedAccent.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_add_task),
                    tint = animatedAccent,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
fun ThemePresetStrip(
    selectedTheme: GlassThemePreset,
    onSelectTheme: (GlassThemePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(
            items = GlassThemePreset.entries,
            key = { it.id },
        ) { preset ->
            val isSelected = preset == selectedTheme
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.03f else 1f,
                animationSpec = spring(dampingRatio = 0.7f),
                label = "theme_pill_scale",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) preset.accentColor else GlassBorderSubtle,
                label = "theme_pill_border",
            )

            Row(
                modifier = Modifier
                    .scale(scale)
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isSelected) preset.glassFillColor else GlassSurface
                    )
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(16.dp),
                    )
                    .clickable { onSelectTheme(preset) }
                    .padding(horizontal = 16.dp)
                    .testTag("theme_preset_${preset.id}"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(preset.accentColor),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = preset.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) TextPrimary else TextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun TaskItemCard(
    task: TodoTaskEntity,
    accentColor: Color,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor by animateColorAsState(
        targetValue = if (task.isCompleted) TextMuted else TextPrimary,
        label = "task_text_color",
    )
    val borderColor by animateColorAsState(
        targetValue = if (task.isCompleted) Color(0x14FFFFFF) else GlassBorderSubtle,
        label = "task_card_border",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(GlassSurface)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        if (task.isCompleted) Color.Transparent else GlassSheenTop.copy(alpha = 0.08f),
                        Color.Transparent,
                    )
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onToggle)
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
            .testTag("task_item_${task.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedGlassCheckbox(
            checked = task.isCompleted,
            accentColor = accentColor,
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = task.title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            ),
            color = textColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp, horizontal = 4.dp),
        )
        IconButton(
            onClick = onEdit,
            modifier = Modifier
                .size(48.dp)
                .testTag("edit_task_${task.id}"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.cd_edit_task),
                tint = TextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .size(48.dp)
                .testTag("delete_task_${task.id}"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_delete_task),
                tint = TextMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun AnimatedGlassCheckbox(
    checked: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "checkbox_scale",
    )
    val fill by animateColorAsState(
        targetValue = if (checked) accentColor else Color.Transparent,
        label = "checkbox_fill",
    )
    val stroke by animateColorAsState(
        targetValue = if (checked) accentColor else TextSecondary.copy(alpha = 0.65f),
        label = "checkbox_stroke",
    )

    Box(
        modifier = modifier
            .size(22.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(fill)
            .border(width = 1.8.dp, color = stroke, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = checked,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "checkbox_icon",
        ) { isChecked ->
            if (isChecked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color(0xFF0A0C10),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
fun FloatingQuickAddDock(
    text: String,
    onTextChange: (String) -> Unit,
    onSubmit: () -> Unit,
    activePreset: GlassThemePreset,
    modifier: Modifier = Modifier,
) {
    val animatedAccent by animateColorAsState(
        targetValue = activePreset.accentColor,
        label = "dock_accent",
    )
    val animatedBorder by animateColorAsState(
        targetValue = activePreset.borderColor,
        label = "dock_border",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xEB12151E),
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, animatedBorder, RoundedCornerShape(22.dp))
                .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp),
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = stringResource(R.string.quick_add_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = text,
                    onValueChange = onTextChange,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                    cursorBrush = SolidColor(animatedAccent),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onSubmit() },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_add_input"),
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val canSubmit = text.isNotBlank()
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (canSubmit) animatedAccent else animatedAccent.copy(alpha = 0.2f)
                    )
                    .clickable(enabled = canSubmit, onClick = onSubmit)
                    .testTag("home_add_submit_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_add_task),
                    tint = if (canSubmit) activePreset.badgeTextColor else TextMuted,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

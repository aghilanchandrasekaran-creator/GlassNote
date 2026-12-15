package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TodoTaskEntity
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.TaskTag
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSheenTop
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TaskItemCard(
    task: TodoTaskEntity,
    accentColor: Color,
    strikeoutStyle: StrikeoutStyle,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSelectTag: (TaskTag) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTagMenu by remember { mutableStateOf(false) }
    val taskTag = task.tag
    val hasTag = taskTag != TaskTag.NONE

    val textColor by animateColorAsState(
        targetValue = if (task.isCompleted) TextMuted else TextPrimary,
        label = "task_text_color",
    )
    val borderColor by animateColorAsState(
        targetValue = if (task.isCompleted) Color(0x14FFFFFF) else GlassBorderSubtle,
        label = "task_card_border",
    )
    val cardShape = remember { RoundedCornerShape(18.dp) }
    val activeSheen = remember {
        Brush.verticalGradient(
            colors = listOf(
                GlassSheenTop.copy(alpha = 0.08f),
                Color.Transparent,
            )
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(GlassSurface)
            .then(if (task.isCompleted) Modifier else Modifier.background(activeSheen))
            .border(1.dp, borderColor, cardShape)
            .clickable(onClick = onToggle)
            .padding(start = if (hasTag) 10.dp else 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
            .testTag("task_item_${task.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasTag) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(28.dp)
                    .clip(CircleShape)
                    .background(taskTag.color.copy(alpha = if (task.isCompleted) 0.45f else 1f)),
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        AnimatedGlassCheckbox(
            checked = task.isCompleted,
            accentColor = if (hasTag) taskTag.color else accentColor,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                StrikeoutTaskTitle(
                    text = task.title,
                    isCompleted = task.isCompleted,
                    strikeoutStyle = strikeoutStyle,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                    ),
                    color = textColor,
                    strikeColor = if (hasTag) taskTag.color else accentColor,
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Box(modifier = Modifier.padding(start = 4.dp)) {
                TaskTagBadge(
                    tag = taskTag,
                    onClick = { showTagMenu = true },
                    modifier = Modifier.testTag("task_tag_badge_${task.id}"),
                )
                DropdownMenu(
                    expanded = showTagMenu,
                    onDismissRequest = { showTagMenu = false },
                    modifier = Modifier.background(ObsidianSurface),
                ) {
                    TaskTag.entries.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(option.color),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = option.displayName,
                                        color = if (option == taskTag) option.color else TextPrimary,
                                        fontWeight = if (option == taskTag) FontWeight.Bold else FontWeight.Normal,
                                    )
                                }
                            },
                            onClick = {
                                showTagMenu = false
                                onSelectTag(option)
                            },
                        )
                    }
                }
            }
        }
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
fun StrikeoutTaskTitle(
    text: String,
    isCompleted: Boolean,
    strikeoutStyle: StrikeoutStyle,
    style: TextStyle,
    color: Color,
    strikeColor: Color,
    modifier: Modifier = Modifier,
) {
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val strikeProgress by animateFloatAsState(
        targetValue = if (isCompleted) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "strike_progress",
    )

    Text(
        text = text,
        style = style,
        color = color,
        maxLines = 1,
        softWrap = false,
        onTextLayout = { layoutResult = it },
        modifier = modifier.drawWithCache {
            val layout = layoutResult
            val hasLine = layout != null && layout.lineCount > 0
            val startX = if (hasLine) layout!!.getLineLeft(0) else 0f
            val fullEndX = if (hasLine) layout!!.getLineRight(0) else 0f
            val midY = if (hasLine) (layout!!.getLineTop(0) + layout.getLineBottom(0)) / 2f else 0f
            val strokeWidthPx = 1.7.dp.toPx()

            val cachedPath = if (!hasLine || fullEndX <= startX || strikeoutStyle == StrikeoutStyle.REGULAR) {
                null
            } else {
                when (strikeoutStyle) {
                    StrikeoutStyle.SQUIGGLY -> Path().apply {
                        val waveLength = 9.dp.toPx()
                        val amplitude = 2.3.dp.toPx()
                        moveTo(startX, midY)
                        var x = startX + 2f
                        while (x <= fullEndX) {
                            val y = midY + sin(((x - startX) / waveLength) * 2f * PI.toFloat()) * amplitude
                            lineTo(x, y)
                            x += 2f
                        }
                        if (x - 2f < fullEndX) {
                            val y = midY + sin(((fullEndX - startX) / waveLength) * 2f * PI.toFloat()) * amplitude
                            lineTo(fullEndX, y)
                        }
                    }
                    StrikeoutStyle.ZIGZAG -> Path().apply {
                        val step = 4.5.dp.toPx()
                        val amplitude = 2.5.dp.toPx()
                        moveTo(startX, midY)
                        var x = startX + step
                        var up = true
                        while (x <= fullEndX) {
                            lineTo(x, if (up) midY - amplitude else midY + amplitude)
                            up = !up
                            x += step
                        }
                        if (x - step < fullEndX) {
                            lineTo(fullEndX, midY)
                        }
                    }
                    StrikeoutStyle.REGULAR -> null
                }
            }

            onDrawWithContent {
                drawContent()
                if (strikeProgress > 0.01f && hasLine && fullEndX > startX) {
                    val currentEndX = startX + (fullEndX - startX) * strikeProgress
                    val activeStrikeColor = if (strikeoutStyle == StrikeoutStyle.REGULAR) {
                        color.copy(alpha = 0.9f)
                    } else {
                        strikeColor.copy(alpha = 0.9f)
                    }
                    if (cachedPath == null) {
                        drawLine(
                            color = activeStrikeColor,
                            start = Offset(startX, midY),
                            end = Offset(currentEndX, midY),
                            strokeWidth = strokeWidthPx,
                            cap = StrokeCap.Round,
                        )
                    } else {
                        clipRect(
                            left = startX - 2f,
                            top = 0f,
                            right = currentEndX + 2f,
                            bottom = size.height,
                        ) {
                            drawPath(
                                path = cachedPath,
                                color = activeStrikeColor,
                                style = Stroke(
                                    width = strokeWidthPx,
                                    cap = StrokeCap.Round,
                                    join = if (strikeoutStyle == StrikeoutStyle.SQUIGGLY) {
                                        StrokeJoin.Round
                                    } else {
                                        StrokeJoin.Miter
                                    },
                                ),
                            )
                        }
                    }
                }
            }
        },
    )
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
    selectedTag: TaskTag,
    onTextChange: (String) -> Unit,
    onSelectTag: (TaskTag) -> Unit,
    onSubmit: () -> Unit,
    activePreset: GlassThemePreset,
    modifier: Modifier = Modifier,
) {
    var showTagStrip by remember { mutableStateOf(false) }
    val animatedAccent by animateColorAsState(
        targetValue = activePreset.accentColor,
        label = "dock_accent",
    )
    val animatedBorder by animateColorAsState(
        targetValue = activePreset.borderColor,
        label = "dock_border",
    )
    val dockShape = remember { RoundedCornerShape(22.dp) }

    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = showTagStrip || text.isNotBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            TaskTagSelectorRow(
                selectedTag = selectedTag,
                onSelectTag = onSelectTag,
                testTagPrefix = "home_dock_tag",
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xEB12151E),
            shape = dockShape,
            tonalElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, animatedBorder, dockShape)
                    .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val hasCustomTag = selectedTag != TaskTag.NONE
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (hasCustomTag) selectedTag.color.copy(alpha = 0.18f) else Color(0x14FFFFFF)
                        )
                        .clickable { showTagStrip = !showTagStrip }
                        .testTag("home_add_tag_toggle"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (hasCustomTag) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(selectedTag.color),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Label,
                            contentDescription = "Choose category tag",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 10.dp),
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = if (hasCustomTag) {
                                "Add ${selectedTag.displayName.lowercase()} task…"
                            } else {
                                stringResource(R.string.quick_add_hint)
                            },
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
}

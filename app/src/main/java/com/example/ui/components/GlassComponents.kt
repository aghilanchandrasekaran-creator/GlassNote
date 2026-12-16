package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.theme.glass
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TaskItemCard(
    task: TodoTaskEntity,
    accentColor: Color,
    strikeoutStyle: StrikeoutStyle,
    celebrationEnabled: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSelectTag: (TaskTag) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    var showTagMenu by remember { mutableStateOf(false) }
    val taskTag = task.tag
    val hasTag = taskTag != TaskTag.NONE
    val rowAccent = if (hasTag) taskTag.displayColor(palette.isLight) else accentColor

    var wasCompleted by remember { mutableStateOf(task.isCompleted) }
    val rowSweep = remember { Animatable(0f) }
    LaunchedEffect(task.isCompleted) {
        if (task.isCompleted && !wasCompleted) {
            rowSweep.snapTo(0f)
            rowSweep.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
            )
            rowSweep.snapTo(0f)
        } else if (!task.isCompleted) {
            rowSweep.snapTo(0f)
        }
        wasCompleted = task.isCompleted
    }

    val textColor by animateColorAsState(
        targetValue = if (task.isCompleted) palette.textMuted else palette.textPrimary,
        label = "task_text_color",
    )
    val borderColor by animateColorAsState(
        targetValue = if (task.isCompleted) palette.pillBorder.copy(alpha = 0.55f) else palette.glassBorderSubtle,
        label = "task_card_border",
    )
    val cardShape = remember { RoundedCornerShape(18.dp) }
    val activeSheen = remember(palette.isLight) {
        Brush.verticalGradient(
            colors = listOf(
                palette.glassSheenTop.copy(alpha = if (palette.isLight) 0.35f else 0.08f),
                Color.Transparent,
            )
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = rowSweep.value
                val microScale = if (p > 0.005f && p < 0.995f) {
                    1f - 0.018f * sin(p * PI.toFloat())
                } else {
                    1f
                }
                scaleX = microScale
                scaleY = microScale
            }
            .clip(cardShape)
            .background(palette.glassSurface)
            .then(if (task.isCompleted) Modifier else Modifier.background(activeSheen))
            .drawWithCache {
                onDrawWithContent {
                    drawContent()
                    val p = rowSweep.value
                    if (p > 0.005f && p < 0.995f) {
                        val bandHalf = size.width * 0.22f
                        val center = size.width * p
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    rowAccent.copy(alpha = 0.16f * sin(p * PI.toFloat())),
                                    Color.Transparent,
                                ),
                                startX = center - bandHalf,
                                endX = center + bandHalf,
                            )
                        )
                    }
                }
            }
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
                    .background(rowAccent.copy(alpha = if (task.isCompleted) 0.45f else 1f)),
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        AnimatedGlassCheckbox(
            checked = task.isCompleted,
            accentColor = rowAccent,
            celebrationEnabled = celebrationEnabled,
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
                    strikeColor = rowAccent,
                    celebrationEnabled = celebrationEnabled,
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
                    modifier = Modifier.background(palette.surface),
                ) {
                    TaskTag.entries.forEach { option ->
                        val optionColor = option.displayColor(palette.isLight)
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(optionColor),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = option.displayName,
                                        color = if (option == taskTag) optionColor else palette.textPrimary,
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
                tint = palette.textSecondary,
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
                tint = palette.textMuted,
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
    celebrationEnabled: Boolean = true,
) {
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var wasCompleted by remember { mutableStateOf(isCompleted) }
    val finishFlash = remember { Animatable(0f) }

    LaunchedEffect(isCompleted) {
        if (isCompleted && !wasCompleted) {
            kotlinx.coroutines.delay(460L)
            finishFlash.snapTo(1f)
            finishFlash.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            )
        } else if (!isCompleted) {
            finishFlash.snapTo(0f)
        }
        wasCompleted = isCompleted
    }

    val strikeProgress by animateFloatAsState(
        targetValue = if (isCompleted) 1f else 0f,
        animationSpec = if (isCompleted) {
            tween(durationMillis = 540, easing = FastOutSlowInEasing)
        } else {
            tween(durationMillis = 220, easing = FastOutSlowInEasing)
        },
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
            val baseStrokeWidthPx = 1.9.dp.toPx()

            val cachedPath = if (!hasLine || fullEndX <= startX || strikeoutStyle == StrikeoutStyle.REGULAR) {
                null
            } else {
                when (strikeoutStyle) {
                    StrikeoutStyle.SQUIGGLY -> Path().apply {
                        val waveLength = 9.dp.toPx()
                        val amplitude = 2.4.dp.toPx()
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
                        val amplitude = 2.6.dp.toPx()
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
                    val flash = finishFlash.value
                    val strokeWidthPx = baseStrokeWidthPx + (0.9.dp.toPx() * flash)
                    val activeStrikeColor = if (strikeoutStyle == StrikeoutStyle.REGULAR && !celebrationEnabled) {
                        color.copy(alpha = 0.92f)
                    } else {
                        strikeColor.copy(alpha = (0.92f + 0.08f * flash).coerceAtMost(1f))
                    }

                    // Soft ink-slash halo sweep during animation
                    if (isCompleted && strikeProgress in 0.02f..0.98f) {
                        val tailStart = (currentEndX - 26.dp.toPx()).coerceAtLeast(startX)
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, strikeColor.copy(alpha = 0.34f)),
                                startX = tailStart,
                                endX = currentEndX,
                            ),
                            start = Offset(tailStart, midY),
                            end = Offset(currentEndX, midY),
                            strokeWidth = 7.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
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

                    // Luminous nib spark while the strikeout cuts across the task
                    if (isCompleted && strikeProgress in 0.02f..0.97f) {
                        val tip = Offset(currentEndX, midY)
                        drawCircle(
                            color = strikeColor.copy(alpha = 0.42f),
                            radius = 6.5.dp.toPx(),
                            center = tip,
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.95f),
                            radius = 2.2.dp.toPx(),
                            center = tip,
                        )
                    } else if (flash > 0.02f) {
                        drawLine(
                            color = strikeColor.copy(alpha = 0.45f * flash),
                            start = Offset(startX, midY),
                            end = Offset(fullEndX, midY),
                            strokeWidth = strokeWidthPx * 1.4f,
                            cap = StrokeCap.Round,
                        )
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
    @Suppress("UNUSED_PARAMETER") celebrationEnabled: Boolean = true,
) {
    val palette = MaterialTheme.glass
    var wasChecked by remember { mutableStateOf(checked) }
    val ringProgress = remember { Animatable(0f) }
    var isPopping by remember { mutableStateOf(false) }

    LaunchedEffect(checked) {
        if (checked && !wasChecked) {
            isPopping = true
            ringProgress.snapTo(0f)
            ringProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing),
            )
            isPopping = false
        } else if (!checked) {
            ringProgress.snapTo(0f)
            isPopping = false
        }
        wasChecked = checked
    }

    val scale by animateFloatAsState(
        targetValue = when {
            isPopping -> 1.2f
            checked -> 1f
            else -> 0.92f
        },
        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium),
        label = "checkbox_scale",
    )
    val fill by animateColorAsState(
        targetValue = if (checked) accentColor else Color.Transparent,
        label = "checkbox_fill",
    )
    val stroke by animateColorAsState(
        targetValue = if (checked) accentColor else palette.textSecondary.copy(alpha = 0.65f),
        label = "checkbox_stroke",
    )

    Box(
        modifier = modifier
            .size(28.dp)
            .drawWithCache {
                onDrawBehind {
                    val p = ringProgress.value
                    if (p > 0f && p < 1f) {
                        val radius = (size.minDimension * 0.42f) + (size.minDimension * 0.48f * p)
                        drawCircle(
                            color = accentColor.copy(alpha = (1f - p) * 0.65f),
                            radius = radius,
                            style = Stroke(width = 2.dp.toPx() * (1f - p * 0.6f)),
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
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
                        tint = palette.checkIconOnFill,
                        modifier = Modifier.size(14.dp),
                    )
                }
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
    val palette = MaterialTheme.glass
    var showTagStrip by remember { mutableStateOf(false) }
    val animatedAccent by animateColorAsState(
        targetValue = activePreset.accentColor(palette.isLight),
        label = "dock_accent",
    )
    val animatedBorder by animateColorAsState(
        targetValue = activePreset.borderColor(palette.isLight),
        label = "dock_border",
    )
    val selectedTagColor = selectedTag.displayColor(palette.isLight)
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
            color = palette.dockBackground,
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
                            if (hasCustomTag) selectedTagColor.copy(alpha = 0.18f) else palette.pillBackground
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
                                .background(selectedTagColor),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Label,
                            contentDescription = "Choose category tag",
                            tint = palette.textSecondary,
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
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = onTextChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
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
                        tint = if (canSubmit) activePreset.badgeTextColor(palette.isLight) else palette.textMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

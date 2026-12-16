package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.TaskTag
import com.example.model.WidgetCornerStyle
import com.example.ui.components.CategoryFilterBar
import com.example.ui.components.CelebrationEvent
import com.example.ui.components.CelebrationHostOverlay
import com.example.ui.components.CustomizeSectionCard
import com.example.ui.components.FloatingQuickAddDock
import com.example.ui.components.LiveWidgetPreviewCard
import com.example.ui.components.TaskItemCard
import com.example.ui.theme.glass
import com.example.ui.viewmodel.GlassNoteUiState
import com.example.util.LauncherIconManager
import com.example.util.SoundEffectPlayer
import com.example.util.StrikeoutHaptics
import com.example.widget.GlassNoteWidgetReceiver
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    uiState: GlassNoteUiState,
    onAddTask: (String, TaskTag) -> Unit,
    onToggleTask: (Long) -> Unit,
    onEditTask: (Long) -> Unit,
    onUpdateTaskTag: (Long, TaskTag) -> Unit,
    onSelectFilterTag: (TaskTag?) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onClearCompleted: () -> Unit,
    onSelectTheme: (GlassThemePreset) -> Unit,
    onSetLightMode: (Boolean) -> Unit,
    onSelectTransparency: (Int) -> Unit,
    onSelectMinimizedCornerStyle: (WidgetCornerStyle) -> Unit,
    onSelectExpandedCornerStyle: (WidgetCornerStyle) -> Unit,
    onSelectStrikeoutStyle: (StrikeoutStyle) -> Unit,
    onToggleCompletionCelebration: (Boolean) -> Unit,
    onToggleStrikeoutVibration: (Boolean) -> Unit,
    onToggleCompletionSound: (Boolean) -> Unit,
    onToggleWidgetMinimized: () -> Unit,
    onToggleShowCompletedInWidget: (Boolean) -> Unit,
    onLaunchQuickAddOverlay: () -> Unit,
    onTransparencyPeekChanged: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var draftTask by remember { mutableStateOf("") }
    var draftTag by remember { mutableStateOf(TaskTag.NONE) }
    var activeCelebration by remember { mutableStateOf<CelebrationEvent?>(null) }

    var isScrubbingTransparency by remember { mutableStateOf(false) }
    var scrubPreviewPercent by remember(uiState.preferences.widgetTransparency) {
        mutableIntStateOf(uiState.preferences.widgetTransparency)
    }
    var sliderCenterY by remember { mutableFloatStateOf(Float.MAX_VALUE) }
    var rootHeightPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isScrubbingTransparency) {
        onTransparencyPeekChanged(isScrubbingTransparency)
    }

    val chromeAlpha by animateFloatAsState(
        targetValue = if (isScrubbingTransparency) 0f else 1f,
        animationSpec = tween(durationMillis = if (isScrubbingTransparency) 160 else 240),
        label = "home_chrome_alpha",
    )

    val palette = MaterialTheme.glass
    val isLightMode = uiState.preferences.isLightMode
    val celebrationEnabled = uiState.preferences.completionCelebrationEnabled
    val vibrationEnabled = uiState.preferences.strikeoutVibrationEnabled
    val soundEnabled = uiState.preferences.completionSoundEnabled
    LaunchedEffect(celebrationEnabled) {
        if (!celebrationEnabled) {
            activeCelebration = null
        }
    }

    val handleToggleTask: (Long) -> Unit = { taskId ->
        val target = uiState.tasks.firstOrNull { it.id == taskId }
        if (target != null && !target.isCompleted) {
            if (vibrationEnabled) {
                StrikeoutHaptics.playStrikeoutFeel(context)
            }
            if (soundEnabled) {
                SoundEffectPlayer.playCheckOffChime(context)
            }
            if (celebrationEnabled) {
                activeCelebration = CelebrationEvent(
                    eventId = System.nanoTime(),
                    taskTitle = target.title,
                    tag = target.tag,
                    remainingActiveCount = (uiState.activeCount - 1).coerceAtLeast(0),
                )
            }
        } else if (target != null && target.isCompleted && soundEnabled) {
            SoundEffectPlayer.playUncheckTap(context)
        }
        onToggleTask(taskId)
    }

    val activePreset = uiState.preferences.themePreset
    val animatedGlow by animateColorAsState(
        targetValue = activePreset.accentGlowColor(isLightMode),
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "ambient_glow",
    )
    val animatedAccent by animateColorAsState(
        targetValue = activePreset.accentColor(isLightMode),
        label = "screen_accent",
    )

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .graphicsLayer { alpha = chromeAlpha }
                    .navigationBarsPadding()
                    .padding(bottom = 84.dp),
            )
        },
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { rootHeightPx = it.height.toFloat() }
                .background(palette.canvasBackground.copy(alpha = chromeAlpha)),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Subtle ambient radial glass aura matching selected theme color
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = chromeAlpha }
                    .drawWithCache {
                        val glowCenter = Offset(size.width * 0.25f, size.height * 0.08f)
                        val glowRadius = size.maxDimension * 0.55f
                        val glowBrush = Brush.radialGradient(
                            colors = listOf(animatedGlow, Color.Transparent),
                            center = glowCenter,
                            radius = glowRadius,
                        )
                        onDrawBehind {
                            drawCircle(
                                brush = glowBrush,
                                radius = glowRadius,
                                center = glowCenter,
                            )
                        }
                    },
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                // Top Minimal Header with generous spacing
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = chromeAlpha }
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (uiState.activeCount == 0) {
                                "ALL TASKS COMPLETE"
                            } else {
                                "${uiState.activeCount} ACTIVE NOTES"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = animatedAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // One-tap Pin Home Screen Widget button
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.glassSurface)
                            .border(
                                1.dp,
                                activePreset.borderColor(isLightMode),
                                RoundedCornerShape(16.dp),
                            )
                            .clickable {
                                requestPinWidget(
                                    context = context,
                                    onFeedback = { message ->
                                        scope.launch { snackbarHostState.showSnackbar(message) }
                                    },
                                )
                            }
                            .padding(horizontal = 16.dp)
                            .testTag("pin_widget_button"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = stringResource(R.string.action_pin_widget),
                            tint = animatedAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_pin_widget),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary,
                            maxLines = 1,
                        )
                    }
                }

                // Scrollable Workspace (never overlapped by bottom input dock!)
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp),
                ) {
                    // Live Interactive Widget Preview + Show Completed Switch
                    item(key = "widget_preview") {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .graphicsLayer { alpha = chromeAlpha },
                        ) {
                            LiveWidgetPreviewCard(
                                theme = activePreset,
                                widgetTransparency = uiState.preferences.widgetTransparency,
                                minimizedCornerStyle = uiState.preferences.minimizedCornerStyle,
                                expandedCornerStyle = uiState.preferences.expandedCornerStyle,
                                strikeoutStyle = uiState.preferences.strikeoutStyle,
                                tasks = uiState.tasks,
                                isMinimized = uiState.preferences.isWidgetMinimized,
                                showCompletedInWidget = uiState.preferences.showCompletedInWidget,
                                celebrationEnabled = celebrationEnabled,
                                onToggleMinimized = onToggleWidgetMinimized,
                                onToggleTask = handleToggleTask,
                                onEditTask = onEditTask,
                                onQuickAddClick = onLaunchQuickAddOverlay,
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorderSubtle, RoundedCornerShape(16.dp))
                                    .clickable {
                                        onToggleShowCompletedInWidget(
                                            !uiState.preferences.showCompletedInWidget
                                        )
                                    }
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Show completed in widget",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                )
                                Switch(
                                    checked = uiState.preferences.showCompletedInWidget,
                                    onCheckedChange = onToggleShowCompletedInWidget,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = activePreset.badgeTextColor(isLightMode),
                                        checkedTrackColor = animatedAccent,
                                        uncheckedThumbColor = palette.textSecondary,
                                        uncheckedTrackColor = palette.inactiveSwitchTrack,
                                        uncheckedBorderColor = palette.glassBorderSubtle,
                                    ),
                                    modifier = Modifier.testTag("toggle_show_completed_chip"),
                                )
                            }
                        }
                    }

                    // Dedicated Customize Section (replaces Sticky Theme strip)
                    item(key = "customize_section") {
                        Spacer(modifier = Modifier.height(18.dp))
                        CustomizeSectionCard(
                            selectedTheme = activePreset,
                            isLightMode = isLightMode,
                            widgetTransparency = uiState.preferences.widgetTransparency,
                            minimizedCornerStyle = uiState.preferences.minimizedCornerStyle,
                            expandedCornerStyle = uiState.preferences.expandedCornerStyle,
                            strikeoutStyle = uiState.preferences.strikeoutStyle,
                            completionCelebrationEnabled = celebrationEnabled,
                            strikeoutVibrationEnabled = vibrationEnabled,
                            completionSoundEnabled = soundEnabled,
                            isScrubbingTransparency = isScrubbingTransparency,
                            chromeAlpha = chromeAlpha,
                            onSelectTheme = onSelectTheme,
                            onSetLightMode = onSetLightMode,
                            onSelectTransparency = onSelectTransparency,
                            onTransparencyScrubChanged = { scrubbing, live ->
                                isScrubbingTransparency = scrubbing
                                scrubPreviewPercent = live
                            },
                            onTransparencyBoundsYChanged = { centerY ->
                                sliderCenterY = centerY
                            },
                            onSelectMinimizedCornerStyle = onSelectMinimizedCornerStyle,
                            onSelectExpandedCornerStyle = onSelectExpandedCornerStyle,
                            onSelectStrikeoutStyle = onSelectStrikeoutStyle,
                            onToggleCompletionCelebration = onToggleCompletionCelebration,
                            onToggleStrikeoutVibration = onToggleStrikeoutVibration,
                            onToggleCompletionSound = onToggleCompletionSound,
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                    }

                    // Checklist Section Header + Category Filters
                    item(key = "tasks_header") {
                        Column(modifier = Modifier.graphicsLayer { alpha = chromeAlpha }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 22.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                            Text(
                                text = "CHECKLIST",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted,
                                modifier = Modifier.weight(1f),
                            )
                            AnimatedVisibility(
                                visible = uiState.completedCount > 0,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                TextButton(
                                    onClick = onClearCompleted,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("clear_completed_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_clear_done),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = animatedAccent,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        CategoryFilterBar(
                            selectedTag = uiState.selectedFilterTag,
                            totalCount = uiState.tasks.size,
                            tagCounts = uiState.tagCounts,
                            themeAccent = animatedAccent,
                            onSelectFilter = { tag ->
                                onSelectFilterTag(tag)
                                draftTag = tag ?: TaskTag.NONE
                            },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    // Empty State or Filtered Task Items
                    if (uiState.isLoaded && uiState.tasks.isEmpty()) {
                        item(key = "empty_state") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer { alpha = chromeAlpha }
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorderSubtle, RoundedCornerShape(22.dp))
                                    .padding(vertical = 30.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(activePreset.accentGlowColor(isLightMode)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Layers,
                                        contentDescription = null,
                                        tint = animatedAccent,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "A clean slate",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Jot a note below or pin GlassNote to your home screen for instant check-offs.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                )
                            }
                        }
                    } else if (uiState.isLoaded && uiState.filteredTasks.isEmpty() && uiState.selectedFilterTag != null) {
                        val activeFilter = uiState.selectedFilterTag
                        item(key = "filtered_empty_state") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer { alpha = chromeAlpha }
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorderSubtle, RoundedCornerShape(22.dp))
                                    .padding(vertical = 24.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "No ${activeFilter.displayName} tasks",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Add a task below to tag it as ${activeFilter.displayName}, or view all tasks.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                TextButton(
                                    onClick = { onSelectFilterTag(null) },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("show_all_tasks_button"),
                                ) {
                                    Text(
                                        text = "Show All Tasks",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = animatedAccent,
                                    )
                                }
                            }
                        }
                    } else {
                        items(
                            items = uiState.filteredTasks,
                            key = { task -> task.id },
                        ) { task ->
                            TaskItemCard(
                                task = task,
                                accentColor = animatedAccent,
                                strikeoutStyle = uiState.preferences.strikeoutStyle,
                                celebrationEnabled = celebrationEnabled,
                                onToggle = { handleToggleTask(task.id) },
                                onEdit = { onEditTask(task.id) },
                                onDelete = { onDeleteTask(task.id) },
                                onSelectTag = { newTag -> onUpdateTaskTag(task.id, newTag) },
                                modifier = Modifier
                                    .graphicsLayer { alpha = chromeAlpha }
                                    .animateItem(
                                        fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        placementSpec = spring(
                                            dampingRatio = 0.85f,
                                            stiffness = Spring.StiffnessMediumLow,
                                        ),
                                        fadeOutSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    )
                                    .padding(horizontal = 20.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                // Bottom Input Dock inside Column so tasks never overlap behind it
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = chromeAlpha }
                        .background(palette.canvasBackground)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    FloatingQuickAddDock(
                        text = draftTask,
                        selectedTag = draftTag,
                        onTextChange = { draftTask = it },
                        onSelectTag = { draftTag = it },
                        onSubmit = {
                            if (draftTask.isNotBlank()) {
                                onAddTask(draftTask, draftTag)
                                draftTask = ""
                            }
                        },
                        activePreset = activePreset,
                    )
                }
            }

            // Floating Home Screen Peek Preview while scrubbing transparency
            val showPreviewAtTop = rootHeightPx <= 0f || sliderCenterY >= rootHeightPx * 0.42f
            AnimatedVisibility(
                visible = isScrubbingTransparency,
                enter = fadeIn(tween(durationMillis = 150)),
                exit = fadeOut(tween(durationMillis = 180)),
                modifier = Modifier
                    .align(if (showPreviewAtTop) Alignment.TopCenter else Alignment.BottomCenter)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("peek_home_widget_preview"),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.dockBackground.copy(alpha = 0.88f))
                            .border(0.85.dp, activePreset.borderColor(isLightMode), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "${stringResource(R.string.transparency_peek_badge)} • $scrubPreviewPercent%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = animatedAccent,
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LiveWidgetPreviewCard(
                        theme = activePreset,
                        widgetTransparency = scrubPreviewPercent,
                        minimizedCornerStyle = uiState.preferences.minimizedCornerStyle,
                        expandedCornerStyle = uiState.preferences.expandedCornerStyle,
                        strikeoutStyle = uiState.preferences.strikeoutStyle,
                        tasks = uiState.tasks,
                        isMinimized = uiState.preferences.isWidgetMinimized,
                        showCompletedInWidget = uiState.preferences.showCompletedInWidget,
                        celebrationEnabled = celebrationEnabled,
                        onToggleMinimized = {},
                        onToggleTask = {},
                        onEditTask = {},
                        onQuickAddClick = {},
                    )
                }
            }

            CelebrationHostOverlay(
                event = activeCelebration,
                theme = activePreset,
                onDismiss = { activeCelebration = null },
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .fillMaxSize(),
            )
        }
    }
}

private fun requestPinWidget(
    context: android.content.Context,
    onFeedback: (String) -> Unit,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, GlassNoteWidgetReceiver::class.java)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            LauncherIconManager.suppressNextBackgroundSwitch()
            val accepted = appWidgetManager.requestPinAppWidget(provider, null, null)
            if (accepted) {
                onFeedback("Follow your launcher prompt to place GlassNote on your home screen.")
            } else {
                onFeedback("Long-press your home screen and choose Widgets → GlassNote.")
            }
        } else {
            onFeedback("Long-press your home screen and choose Widgets → GlassNote.")
        }
    } else {
        onFeedback("Long-press your home screen and choose Widgets → GlassNote.")
    }
}

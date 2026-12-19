package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CalendarMarkStyle
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.TaskTag
import com.example.ui.components.AnimatedGlassCheckbox
import com.example.ui.components.CalendarMarkStyleSelector
import com.example.ui.components.CelebrationEvent
import com.example.ui.components.CelebrationHostOverlay
import com.example.ui.components.CustomizeToggleRow
import com.example.ui.components.HabitCalendarCard
import com.example.ui.components.HabitStreakBarCard
import com.example.ui.components.LiveHabitWidgetPreviewCard
import com.example.ui.components.StrikeoutStylePill
import com.example.ui.components.StrikeoutTaskTitle
import com.example.ui.components.WidgetTransparencyControl
import com.example.ui.theme.glass
import com.example.ui.viewmodel.HabitItemUi
import com.example.ui.viewmodel.HabitTrackerUiState
import com.example.util.HabitDateUtils
import com.example.util.LauncherIconManager
import com.example.util.SoundEffectPlayer
import com.example.util.StrikeoutHaptics
import com.example.widget.GlassNoteHabitWidgetReceiver
import kotlinx.coroutines.launch

@Composable
fun HabitsScreen(
    uiState: HabitTrackerUiState,
    onBackToTasks: () -> Unit,
    onAddHabit: (String) -> Unit,
    onToggleHabitForDate: (Long, Int) -> Unit,
    onSelectHabit: (Long?) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onEditHabit: (Long) -> Unit,
    onDeleteHabit: (Long) -> Unit,
    onSelectCalendarMarkStyle: (CalendarMarkStyle) -> Unit,
    onSelectTransparency: (Int) -> Unit,
    onSelectStrikeoutStyle: (StrikeoutStyle) -> Unit,
    onToggleHabitCelebration: (Boolean) -> Unit,
    onToggleHabitWidgetMinimized: () -> Unit,
    onLaunchQuickAddHabitOverlay: () -> Unit,
    onTransparencyPeekChanged: (Boolean) -> Unit = {},
) {
    BackHandler(onBack = onBackToTasks)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var draftHabit by remember { mutableStateOf("") }
    var showCustomizeCard by rememberSaveable { mutableStateOf(false) }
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
        label = "habits_chrome_alpha",
    )

    val palette = MaterialTheme.glass
    val isLightMode = uiState.preferences.isLightMode
    val activePreset = uiState.preferences.themePreset
    val celebrationEnabled = uiState.preferences.habitCelebrationEnabled
    val vibrationEnabled = uiState.preferences.strikeoutVibrationEnabled
    val soundEnabled = uiState.preferences.completionSoundEnabled
    val doneGreen = if (isLightMode) Color(0xFF16A34A) else Color(0xFF4ADE80)

    LaunchedEffect(celebrationEnabled) {
        if (!celebrationEnabled) {
            activeCelebration = null
        }
    }

    val animatedGlow by animateColorAsState(
        targetValue = activePreset.accentGlowColor(isLightMode),
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "habits_ambient_glow",
    )
    val animatedAccent by animateColorAsState(
        targetValue = activePreset.accentColor(isLightMode),
        label = "habits_screen_accent",
    )

    val handleToggleHabitToday: (Long) -> Unit = { habitId ->
        val item = uiState.habits.firstOrNull { it.habit.id == habitId }
        val wasDone = item?.isDoneToday == true
        if (item != null && !wasDone) {
            if (vibrationEnabled) {
                StrikeoutHaptics.playStrikeoutFeel(context)
            }
            if (soundEnabled) {
                SoundEffectPlayer.playCheckOffChime(context)
            }
            if (celebrationEnabled) {
                val remaining = (uiState.habits.size - uiState.doneTodayCount - 1).coerceAtLeast(0)
                val newStreak = HabitDateUtils.currentStreak(
                    item.completedDateKeys + uiState.todayKey,
                    uiState.todayKey,
                )
                activeCelebration = CelebrationEvent(
                    eventId = System.nanoTime(),
                    taskTitle = item.habit.title,
                    tag = TaskTag.NONE,
                    remainingActiveCount = remaining,
                    isHabit = true,
                    streakDays = newStreak,
                )
            }
        } else if (item != null && wasDone && soundEnabled) {
            SoundEffectPlayer.playUncheckTap(context)
        }
        onToggleHabitForDate(habitId, uiState.todayKey)
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .graphicsLayer { alpha = chromeAlpha }
                    .padding(bottom = 80.dp),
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = chromeAlpha }
                    .drawWithCache {
                        val glowCenter = Offset(size.width * 0.78f, size.height * 0.08f)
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
                // Header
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
                            text = stringResource(R.string.nav_habits),
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (uiState.habits.isEmpty()) {
                                "BUILD DAILY MOMENTUM"
                            } else {
                                "${uiState.doneTodayCount} OF ${uiState.habits.size} DONE TODAY"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.habits.isNotEmpty() && uiState.doneTodayCount == uiState.habits.size) {
                                doneGreen
                            } else {
                                animatedAccent
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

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
                                requestPinHabitWidget(
                                    context = context,
                                    onFeedback = { message ->
                                        scope.launch { snackbarHostState.showSnackbar(message) }
                                    },
                                )
                            }
                            .padding(horizontal = 14.dp)
                            .testTag("pin_habit_widget_button"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_ui_widgets),
                            contentDescription = stringResource(R.string.action_pin_widget),
                            tint = animatedAccent,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_pin_widget),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                // Scrollable Content
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp),
                ) {
                    item(key = "habit_widget_preview") {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .graphicsLayer { alpha = chromeAlpha },
                        ) {
                            LiveHabitWidgetPreviewCard(
                                theme = activePreset,
                                widgetTransparency = uiState.preferences.widgetTransparency,
                                minimizedCornerStyle = uiState.preferences.minimizedCornerStyle,
                                expandedCornerStyle = uiState.preferences.expandedCornerStyle,
                                strikeoutStyle = uiState.preferences.strikeoutStyle,
                                habits = uiState.habits,
                                isMinimized = uiState.preferences.isHabitWidgetMinimized,
                                celebrationEnabled = celebrationEnabled,
                                onToggleMinimized = onToggleHabitWidgetMinimized,
                                onToggleHabitToday = handleToggleHabitToday,
                                onSelectHabit = { habitId -> onSelectHabit(habitId) },
                                onQuickAddClick = onLaunchQuickAddHabitOverlay,
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    item(key = "habit_streak_bar") {
                        HabitStreakBarCard(
                            habits = uiState.habits,
                            selectedHabitId = uiState.selectedHabitId,
                            logsByDateKey = uiState.logsByDateKey,
                            todayKey = uiState.todayKey,
                            accentColor = animatedAccent,
                            modifier = Modifier
                                .graphicsLayer { alpha = chromeAlpha }
                                .padding(horizontal = 20.dp),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    item(key = "habit_calendar") {
                        HabitCalendarCard(
                            habits = uiState.habits,
                            selectedHabitId = uiState.selectedHabitId,
                            logsByDateKey = uiState.logsByDateKey,
                            displayedYear = uiState.displayedYear,
                            displayedMonth = uiState.displayedMonth,
                            todayKey = uiState.todayKey,
                            markStyle = uiState.preferences.calendarMarkStyle,
                            accentColor = animatedAccent,
                            onSelectHabit = onSelectHabit,
                            onShiftMonth = onShiftMonth,
                            modifier = Modifier
                                .graphicsLayer { alpha = chromeAlpha }
                                .padding(horizontal = 20.dp),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Collapsible Habits Customize card (Calendar Day Style + Transparency + Strikeout + Confetti)
                    item(key = "calendar_style_settings") {
                        val cardShape = remember { RoundedCornerShape(16.dp) }
                        val sheenTopAlpha = if (palette.isLight) 0.55f else 0.08f
                        val sheenBrush = Brush.verticalGradient(
                            colors = listOf(
                                palette.glassSheenTop.copy(alpha = sheenTopAlpha * chromeAlpha),
                                Color.Transparent,
                            )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .clip(cardShape)
                                .background(palette.glassSurface.copy(alpha = palette.glassSurface.alpha * chromeAlpha))
                                .background(sheenBrush)
                                .border(
                                    1.dp,
                                    palette.glassBorderSubtle.copy(alpha = palette.glassBorderSubtle.alpha * chromeAlpha),
                                    cardShape,
                                ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer { alpha = chromeAlpha }
                                    .heightIn(min = 58.dp)
                                    .clickable(enabled = !isScrubbingTransparency) {
                                        showCustomizeCard = !showCustomizeCard
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("habit_calendar_settings_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(animatedAccent.copy(alpha = 0.16f))
                                        .border(0.75.dp, animatedAccent.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_ui_tune),
                                        contentDescription = null,
                                        tint = animatedAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                ) {
                                    Text(
                                        text = "Customize",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${uiState.preferences.calendarMarkStyle.displayName} • ${uiState.preferences.widgetTransparency}% • ${uiState.preferences.strikeoutStyle.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = animatedAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    painter = painterResource(
                                        if (showCustomizeCard) R.drawable.ic_ui_expand_less
                                        else R.drawable.ic_ui_expand_more
                                    ),
                                    contentDescription = if (showCustomizeCard) "Collapse habit customize" else "Expand habit customize",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            AnimatedVisibility(
                                visible = showCustomizeCard,
                                enter = fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                    expandVertically(tween(260, easing = FastOutSlowInEasing)),
                                exit = fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                                    shrinkVertically(tween(220, easing = FastOutSlowInEasing)),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 18.dp),
                                ) {
                                    // 1. Calendar Day Style (Green / Crossed / Both)
                                    Column(
                                        modifier = Modifier
                                            .padding(horizontal = 16.dp)
                                            .graphicsLayer { alpha = chromeAlpha },
                                    ) {
                                        CalendarMarkStyleSelector(
                                            selectedStyle = uiState.preferences.calendarMarkStyle,
                                            accentColor = animatedAccent,
                                            onSelectStyle = onSelectCalendarMarkStyle,
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // 2. Home Screen Widget Transparency (stays crisp & unshifted during scrub peek)
                                    Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                                        WidgetTransparencyControl(
                                            transparencyPercent = uiState.preferences.widgetTransparency,
                                            accentColor = animatedAccent,
                                            isScrubbing = isScrubbingTransparency,
                                            onScrubStateChanged = { scrubbing, live ->
                                                isScrubbingTransparency = scrubbing
                                                scrubPreviewPercent = live
                                            },
                                            onSelectTransparency = onSelectTransparency,
                                            onBoundsYChanged = { centerY ->
                                                sliderCenterY = centerY
                                            },
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Column(
                                        modifier = Modifier
                                            .padding(horizontal = 16.dp)
                                            .graphicsLayer { alpha = chromeAlpha },
                                    ) {
                                        // 3. Strikeout Style (Regular / Squiggly / Zig-Zag)
                                        Text(
                                            text = stringResource(R.string.customize_strikeout_style),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            StrikeoutStyle.entries.forEach { strike ->
                                                StrikeoutStylePill(
                                                    strikeStyle = strike,
                                                    isSelected = strike == uiState.preferences.strikeoutStyle,
                                                    accentColor = animatedAccent,
                                                    onClick = { onSelectStrikeoutStyle(strike) },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(18.dp))

                                        // 4. Independent Habits Confetti & Cheer toggle
                                        CustomizeToggleRow(
                                            iconRes = R.drawable.ic_ui_auto_awesome,
                                            title = stringResource(R.string.customize_habit_celebration_title),
                                            subtitle = stringResource(R.string.customize_habit_celebration_subtitle),
                                            enabled = celebrationEnabled,
                                            accentColor = animatedAccent,
                                            badgeTextColor = activePreset.badgeTextColor(isLightMode),
                                            switchTestTag = "toggle_habit_celebration",
                                            onToggle = onToggleHabitCelebration,
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    item(key = "habits_list_header") {
                        Text(
                            text = "DAILY HABITS",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted,
                            modifier = Modifier
                                .graphicsLayer { alpha = chromeAlpha }
                                .padding(horizontal = 22.dp, vertical = 4.dp),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (uiState.isLoaded && uiState.habits.isEmpty()) {
                        item(key = "habits_empty_state") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer { alpha = chromeAlpha }
                                    .padding(horizontal = 20.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorderSubtle, RoundedCornerShape(22.dp))
                                    .padding(vertical = 28.dp, horizontal = 24.dp),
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
                                        painter = painterResource(R.drawable.ic_ui_repeat),
                                        contentDescription = null,
                                        tint = animatedAccent,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "No daily habits yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Add a habit below, check it off every day, and pin the separate Habits widget to your home screen.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                )
                            }
                        }
                    } else {
                        items(
                            items = uiState.habits,
                            key = { item -> item.habit.id },
                        ) { item ->
                            HabitItemCard(
                                item = item,
                                isSelected = uiState.selectedHabitId == item.habit.id,
                                accentColor = animatedAccent,
                                doneGreen = doneGreen,
                                strikeoutStyle = uiState.preferences.strikeoutStyle,
                                celebrationEnabled = celebrationEnabled,
                                onToggleToday = { handleToggleHabitToday(item.habit.id) },
                                onSelect = {
                                    val next = if (uiState.selectedHabitId == item.habit.id) null else item.habit.id
                                    onSelectHabit(next)
                                },
                                onEdit = { onEditHabit(item.habit.id) },
                                onDelete = { onDeleteHabit(item.habit.id) },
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

                // Bottom Inline Quick-Add Habit Dock
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = chromeAlpha }
                        .background(palette.canvasBackground)
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    FloatingQuickAddHabitDock(
                        text = draftHabit,
                        onTextChange = { draftHabit = it },
                        onSubmit = {
                            if (draftHabit.isNotBlank()) {
                                onAddHabit(draftHabit)
                                draftHabit = ""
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
                    modifier = Modifier.testTag("peek_habit_widget_preview"),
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
                    LiveHabitWidgetPreviewCard(
                        theme = activePreset,
                        widgetTransparency = scrubPreviewPercent,
                        minimizedCornerStyle = uiState.preferences.minimizedCornerStyle,
                        expandedCornerStyle = uiState.preferences.expandedCornerStyle,
                        strikeoutStyle = uiState.preferences.strikeoutStyle,
                        habits = uiState.habits,
                        isMinimized = uiState.preferences.isHabitWidgetMinimized,
                        celebrationEnabled = celebrationEnabled,
                        onToggleMinimized = {},
                        onToggleHabitToday = {},
                        onSelectHabit = {},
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

@Composable
private fun HabitItemCard(
    item: HabitItemUi,
    isSelected: Boolean,
    accentColor: Color,
    doneGreen: Color,
    strikeoutStyle: StrikeoutStyle,
    celebrationEnabled: Boolean,
    onToggleToday: () -> Unit,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val cardShape = remember { RoundedCornerShape(18.dp) }
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> accentColor
            item.isDoneToday -> doneGreen.copy(alpha = 0.55f)
            else -> palette.glassBorderSubtle
        },
        label = "habit_card_border",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.glassSurface)
            .border(if (isSelected) 1.4.dp else 1.dp, borderColor, cardShape)
            .clickable(onClick = onSelect)
            .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
            .testTag("habit_item_${item.habit.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleToday)
                .testTag("habit_check_${item.habit.id}"),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedGlassCheckbox(
                checked = item.isDoneToday,
                accentColor = doneGreen,
                celebrationEnabled = celebrationEnabled,
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(end = 6.dp),
            ) {
                StrikeoutTaskTitle(
                    text = item.habit.title,
                    isCompleted = item.isDoneToday,
                    strikeoutStyle = strikeoutStyle,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (item.isDoneToday) FontWeight.Normal else FontWeight.Medium,
                    ),
                    color = if (item.isDoneToday) palette.textMuted else palette.textPrimary,
                    strikeColor = doneGreen,
                    celebrationEnabled = celebrationEnabled,
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ui_flame),
                        contentDescription = null,
                        tint = if (item.currentStreak > 0) doneGreen else palette.textMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (item.currentStreak > 0) "${item.currentStreak} day streak" else "No streak yet",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (item.currentStreak > 0) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (item.currentStreak > 0) doneGreen else palette.textMuted,
                        maxLines = 1,
                    )
                }
                if (isSelected) {
                    Text(
                        text = "• Showing in calendar",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        IconButton(
            onClick = onEdit,
            modifier = Modifier
                .size(48.dp)
                .testTag("edit_habit_${item.habit.id}"),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ui_edit),
                contentDescription = stringResource(R.string.cd_edit_habit),
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .size(48.dp)
                .testTag("delete_habit_${item.habit.id}"),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ui_close),
                contentDescription = stringResource(R.string.cd_delete_habit),
                tint = palette.textMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun FloatingQuickAddHabitDock(
    text: String,
    onTextChange: (String) -> Unit,
    onSubmit: () -> Unit,
    activePreset: GlassThemePreset,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val animatedAccent by animateColorAsState(
        targetValue = activePreset.accentColor(palette.isLight),
        label = "habit_dock_accent",
    )
    val animatedBorder by animateColorAsState(
        targetValue = activePreset.borderColor(palette.isLight),
        label = "habit_dock_border",
    )
    val dockShape = remember { RoundedCornerShape(22.dp) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.dockBackground,
        shape = dockShape,
        tonalElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, animatedBorder, dockShape)
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ui_repeat),
                contentDescription = null,
                tint = animatedAccent,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp),
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = stringResource(R.string.habit_add_hint),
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
                        .testTag("habit_add_input"),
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
                    .testTag("habit_add_submit_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ui_add),
                    contentDescription = stringResource(R.string.cd_add_habit),
                    tint = if (canSubmit) activePreset.badgeTextColor(palette.isLight) else palette.textMuted,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

private fun requestPinHabitWidget(
    context: Context,
    onFeedback: (String) -> Unit,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, GlassNoteHabitWidgetReceiver::class.java)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            LauncherIconManager.suppressNextBackgroundSwitch()
            val accepted = appWidgetManager.requestPinAppWidget(provider, null, null)
            if (accepted) {
                onFeedback("Follow your launcher prompt to place the Habits widget on your home screen.")
            } else {
                onFeedback("Long-press your home screen and choose Widgets → Habits.")
            }
        } else {
            onFeedback("Long-press your home screen and choose Widgets → Habits.")
        }
    } else {
        onFeedback("Long-press your home screen and choose Widgets → Habits.")
    }
}

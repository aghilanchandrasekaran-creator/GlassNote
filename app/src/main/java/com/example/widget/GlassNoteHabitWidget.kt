package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.layout.wrapContentHeight
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.R
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.WidgetPreferences
import com.example.data.repository.HabitRepository
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.WidgetCornerStyle
import com.example.ui.celebration.CelebrationOverlayActivity
import com.example.ui.quickadd.QuickAddActivity
import com.example.util.HabitDateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class WidgetHabitItem(
    val id: Long,
    val title: String,
    val isDoneToday: Boolean,
    val streak: Int,
)

class GlassNoteHabitWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = HabitRepository.getInstance(context)
        val initialHabits = withContext(Dispatchers.IO) {
            runCatching { repository.getAllHabitsOnce() }.getOrDefault(emptyList())
        }
        val initialLogs = withContext(Dispatchers.IO) {
            runCatching { repository.getAllLogsOnce() }.getOrDefault(emptyList())
        }
        val initialPrefs = withContext(Dispatchers.IO) {
            runCatching { repository.getPreferencesOnce() }.getOrDefault(WidgetPreferences())
        }

        provideContent {
            val widgetPrefs = currentState<Preferences>()
            val revision = widgetPrefs[KEY_SYNC_REVISION] ?: 0L
            val habits by repository.habitsFlow.collectAsState(initial = initialHabits)
            val logs by repository.logsFlow.collectAsState(initial = initialLogs)
            val prefs by repository.preferencesFlow.collectAsState(initial = initialPrefs)

            GlassNoteHabitWidgetContent(
                habits = habits,
                logs = logs,
                preferences = prefs,
                syncRevision = revision,
            )
        }
    }

    companion object {
        val KEY_SYNC_REVISION = longPreferencesKey("habit_widget_sync_revision")
    }
}

@Composable
private fun GlassNoteHabitWidgetContent(
    habits: List<HabitEntity>,
    logs: List<HabitLogEntity>,
    preferences: WidgetPreferences,
    @Suppress("UNUSED_PARAMETER") syncRevision: Long,
) {
    val size = LocalSize.current
    val todayKey = HabitDateUtils.todayDateKey()
    val logsByHabit = logs.groupBy({ it.habitId }, { it.dateKey })
    val items = habits.map { habit ->
        val dates = logsByHabit[habit.id]?.toSet().orEmpty()
        WidgetHabitItem(
            id = habit.id,
            title = habit.title,
            isDoneToday = todayKey in dates,
            streak = HabitDateUtils.currentStreak(dates, todayKey),
        )
    }

    val isLightMode = preferences.isLightMode
    val renderMinimized = preferences.isHabitWidgetMinimized || size.height < 98.dp
    val doneTodayCount = items.count { it.isDoneToday }

    if (renderMinimized) {
        MinimizedHabitWidgetStack(
            theme = preferences.themePreset,
            isLightMode = isLightMode,
            transparencyPercent = preferences.widgetTransparency,
            cornerStyle = preferences.minimizedCornerStyle,
            strikeoutStyle = preferences.strikeoutStyle,
            widgetWidth = size.width,
            items = items,
            isManuallyMinimized = preferences.isHabitWidgetMinimized,
            celebrationEnabled = preferences.habitCelebrationEnabled,
        )
    } else {
        ExpandedHabitWidgetCard(
            theme = preferences.themePreset,
            isLightMode = isLightMode,
            transparencyPercent = preferences.widgetTransparency,
            cornerStyle = preferences.expandedCornerStyle,
            strikeoutStyle = preferences.strikeoutStyle,
            widgetWidth = size.width,
            items = items,
            doneTodayCount = doneTodayCount,
            isWide = size.width >= 250.dp,
            celebrationEnabled = preferences.habitCelebrationEnabled,
        )
    }
}

@Composable
private fun MinimizedHabitWidgetStack(
    theme: GlassThemePreset,
    isLightMode: Boolean,
    transparencyPercent: Int,
    cornerStyle: WidgetCornerStyle,
    strikeoutStyle: StrikeoutStyle,
    widgetWidth: Dp,
    items: List<WidgetHabitItem>,
    isManuallyMinimized: Boolean,
    celebrationEnabled: Boolean,
) {
    val primaryText = ColorProvider(if (isLightMode) Color(0xFF0F172A) else Color(0xFFF8FAFC))
    val doneText = ColorProvider(if (isLightMode) Color(0xFF64748B) else Color(0xFF94A3B8))
    val mutedText = ColorProvider(if (isLightMode) Color(0xFF475569) else Color(0xFFCBD5E1))
    val uncheckedColor = if (isLightMode) Color(0xCC475569) else Color(0xCC94A3B8)
    val accentColor = theme.accentColor(isLightMode)
    val doneGreen = ColorProvider(if (isLightMode) Color(0xFF16A34A) else Color(0xFF4ADE80))
    val accentProvider = ColorProvider(accentColor)
    val fillRes = GlassThemePreset.widgetFillRes(cornerStyle, transparencyPercent, isLightMode)
    val frameRes = theme.widgetFrameRes(cornerStyle)
    val iconPillRes = GlassThemePreset.widgetIconPillRes(isLightMode)

    if (items.isEmpty()) {
        Box(
            modifier = GlanceModifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(ImageProvider(fillRes)),
            ) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ImageProvider(frameRes))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = GlanceModifier
                            .width(4.dp)
                            .height(22.dp)
                            .background(accentColor)
                            .cornerRadius(2.dp),
                        content = {},
                    )
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .clickable(
                                actionStartActivity<QuickAddActivity>(
                                    actionParametersOf(QuickAddActivity.KEY_IS_HABIT to true)
                                )
                            ),
                    ) {
                        Text(
                            text = "No habits yet",
                            style = TextStyle(
                                color = primaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                        Text(
                            text = "Tap + to create",
                            style = TextStyle(
                                color = mutedText,
                                fontSize = 11.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    HabitQuickAddButton(accentProvider = accentProvider, pillRes = iconPillRes)
                    if (isManuallyMinimized) {
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        HabitExpandButton(primaryText = primaryText, pillRes = iconPillRes)
                    }
                }
            }
        }
        return
    }

    LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
        itemsIndexed(
            items = items,
            itemId = { _, item -> item.id },
        ) { index, habit ->
            val checkTint = if (habit.isDoneToday) doneGreen else ColorProvider(uncheckedColor)
            val buttonOverhead = if (index == 0) {
                if (isManuallyMinimized) 86.dp else 44.dp
            } else {
                0.dp
            }
            val streakOverhead = if (habit.streak > 0) 34.dp else 0.dp
            val maxTextWidth = (widgetWidth - 68.dp - buttonOverhead - streakOverhead).coerceAtLeast(72.dp)

            Column(modifier = GlanceModifier.fillMaxWidth()) {
                if (index > 0) {
                    Spacer(modifier = GlanceModifier.height(8.dp))
                }
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .background(ImageProvider(fillRes)),
                ) {
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .background(ImageProvider(frameRes))
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(38.dp)
                                .clickable(
                                    if (!habit.isDoneToday && celebrationEnabled) {
                                        actionStartActivity<CelebrationOverlayActivity>(
                                            actionParametersOf(
                                                CelebrationOverlayActivity.KEY_IS_HABIT to true,
                                                CelebrationOverlayActivity.KEY_HABIT_ID to habit.id,
                                            )
                                        )
                                    } else {
                                        actionRunCallback<ToggleHabitTodayAction>(
                                            actionParametersOf(ToggleHabitTodayAction.KEY_HABIT_ID to habit.id)
                                        )
                                    }
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                provider = ImageProvider(
                                    if (habit.isDoneToday) R.drawable.ic_widget_check_on
                                    else R.drawable.ic_widget_check_off
                                ),
                                contentDescription = "Toggle habit for today",
                                modifier = GlanceModifier.size(20.dp),
                                colorFilter = ColorFilter.tint(checkTint),
                            )
                        }

                        Spacer(modifier = GlanceModifier.width(4.dp))

                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .clickable(
                                    actionStartActivity<MainActivity>(
                                        actionParametersOf(
                                            MainActivity.KEY_START_TAB to MainActivity.TAB_HABITS,
                                            MainActivity.KEY_SELECT_HABIT_ID to habit.id,
                                        )
                                    )
                                )
                                .padding(end = 4.dp, top = 4.dp, bottom = 4.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            WidgetTaskTitleText(
                                title = habit.title,
                                isCompleted = habit.isDoneToday,
                                strikeoutStyle = strikeoutStyle,
                                textColor = if (habit.isDoneToday) doneText else primaryText,
                                accentProvider = doneGreen,
                                fontSize = 14.sp,
                                maxWidthDp = maxTextWidth,
                            )
                        }

                        if (habit.streak > 0) {
                            Text(
                                text = "${habit.streak}d",
                                style = TextStyle(
                                    color = if (habit.isDoneToday) doneGreen else accentProvider,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                                modifier = GlanceModifier.padding(end = 4.dp),
                            )
                        }

                        if (index == 0) {
                            Spacer(modifier = GlanceModifier.width(2.dp))
                            HabitQuickAddButton(accentProvider = accentProvider, pillRes = iconPillRes)
                            if (isManuallyMinimized) {
                                Spacer(modifier = GlanceModifier.width(6.dp))
                                HabitExpandButton(primaryText = primaryText, pillRes = iconPillRes)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedHabitWidgetCard(
    theme: GlassThemePreset,
    isLightMode: Boolean,
    transparencyPercent: Int,
    cornerStyle: WidgetCornerStyle,
    strikeoutStyle: StrikeoutStyle,
    widgetWidth: Dp,
    items: List<WidgetHabitItem>,
    doneTodayCount: Int,
    isWide: Boolean,
    celebrationEnabled: Boolean,
) {
    val primaryText = ColorProvider(if (isLightMode) Color(0xFF0F172A) else Color(0xFFF8FAFC))
    val doneText = ColorProvider(if (isLightMode) Color(0xFF64748B) else Color(0xFF94A3B8))
    val mutedText = ColorProvider(if (isLightMode) Color(0xFF475569) else Color(0xFFCBD5E1))
    val accentProvider = ColorProvider(theme.accentColor(isLightMode))
    val doneGreen = ColorProvider(if (isLightMode) Color(0xFF16A34A) else Color(0xFF4ADE80))
    val uncheckedColor = ColorProvider(if (isLightMode) Color(0xCC475569) else Color(0xCC94A3B8))

    val fillRes = GlassThemePreset.widgetFillRes(cornerStyle, transparencyPercent, isLightMode)
    val frameRes = theme.widgetFrameRes(cornerStyle)
    val addBarRes = GlassThemePreset.widgetAddBarRes(cornerStyle, isLightMode)
    val itemRes = GlassThemePreset.widgetItemRes(cornerStyle, isLightMode)
    val iconPillRes = GlassThemePreset.widgetIconPillRes(isLightMode)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(fillRes)),
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(frameRes))
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .height(36.dp)
                        .background(ImageProvider(addBarRes))
                        .clickable(
                            actionStartActivity<QuickAddActivity>(
                                actionParametersOf(QuickAddActivity.KEY_IS_HABIT to true)
                            )
                        )
                        .padding(horizontal = if (isWide) 10.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_plus),
                        contentDescription = "Add new habit",
                        modifier = GlanceModifier.size(16.dp),
                        colorFilter = ColorFilter.tint(accentProvider),
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Text(
                        text = if (isWide) "New habit…" else "Habit…",
                        style = TextStyle(
                            color = mutedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight(),
                    )
                    if (items.isNotEmpty()) {
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        Text(
                            text = if (isWide) "$doneTodayCount/${items.size} TODAY" else "$doneTodayCount/${items.size}",
                            style = TextStyle(
                                color = if (doneTodayCount == items.size) doneGreen else accentProvider,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.width(6.dp))

                Box(
                    modifier = GlanceModifier
                        .size(36.dp)
                        .background(ImageProvider(iconPillRes))
                        .clickable(actionRunCallback<ToggleMinimizeHabitWidgetAction>()),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_collapse),
                        contentDescription = "Minimize habit widget",
                        modifier = GlanceModifier.size(18.dp),
                        colorFilter = ColorFilter.tint(mutedText),
                    )
                }

                Spacer(modifier = GlanceModifier.width(6.dp))

                Box(
                    modifier = GlanceModifier
                        .size(36.dp)
                        .background(ImageProvider(iconPillRes))
                        .clickable(
                            actionStartActivity<MainActivity>(
                                actionParametersOf(MainActivity.KEY_START_TAB to MainActivity.TAB_HABITS)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_ui_calendar),
                        contentDescription = "Open Habit Calendar",
                        modifier = GlanceModifier.size(15.dp),
                        colorFilter = ColorFilter.tint(mutedText),
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (items.isEmpty()) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .background(ImageProvider(itemRes))
                        .clickable(
                            actionStartActivity<QuickAddActivity>(
                                actionParametersOf(QuickAddActivity.KEY_IS_HABIT to true)
                            )
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Start a daily habit",
                            style = TextStyle(
                                color = primaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                        )
                        Spacer(modifier = GlanceModifier.height(3.dp))
                        Text(
                            text = "Tap above to add one",
                            style = TextStyle(
                                color = accentProvider,
                                fontSize = 12.sp,
                            ),
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight(),
                ) {
                    items(
                        items = items,
                        itemId = { item -> item.id },
                    ) { habit ->
                        val maxTextWidth = (widgetWidth - (if (habit.streak > 0) 118.dp else 88.dp)).coerceAtLeast(80.dp)
                        val checkTint = if (habit.isDoneToday) doneGreen else uncheckedColor

                        Column(modifier = GlanceModifier.fillMaxWidth()) {
                            Row(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .background(ImageProvider(itemRes))
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = GlanceModifier
                                        .size(38.dp)
                                        .clickable(
                                            if (!habit.isDoneToday && celebrationEnabled) {
                                                actionStartActivity<CelebrationOverlayActivity>(
                                                    actionParametersOf(
                                                        CelebrationOverlayActivity.KEY_IS_HABIT to true,
                                                        CelebrationOverlayActivity.KEY_HABIT_ID to habit.id,
                                                    )
                                                )
                                            } else {
                                                actionRunCallback<ToggleHabitTodayAction>(
                                                    actionParametersOf(ToggleHabitTodayAction.KEY_HABIT_ID to habit.id)
                                                )
                                            }
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        provider = ImageProvider(
                                            if (habit.isDoneToday) R.drawable.ic_widget_check_on
                                            else R.drawable.ic_widget_check_off
                                        ),
                                        contentDescription = "Toggle habit for today",
                                        modifier = GlanceModifier.size(20.dp),
                                        colorFilter = ColorFilter.tint(checkTint),
                                    )
                                }

                                Box(
                                    modifier = GlanceModifier
                                        .defaultWeight()
                                        .clickable(
                                            actionStartActivity<MainActivity>(
                                                actionParametersOf(
                                                    MainActivity.KEY_START_TAB to MainActivity.TAB_HABITS,
                                                    MainActivity.KEY_SELECT_HABIT_ID to habit.id,
                                                )
                                            )
                                        )
                                        .padding(start = 4.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    WidgetTaskTitleText(
                                        title = habit.title,
                                        isCompleted = habit.isDoneToday,
                                        strikeoutStyle = strikeoutStyle,
                                        textColor = if (habit.isDoneToday) doneText else primaryText,
                                        accentProvider = doneGreen,
                                        fontSize = 13.sp,
                                        maxWidthDp = maxTextWidth,
                                    )
                                }

                                if (habit.streak > 0) {
                                    Text(
                                        text = "${habit.streak}d",
                                        style = TextStyle(
                                            color = if (habit.isDoneToday) doneGreen else accentProvider,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        maxLines = 1,
                                        modifier = GlanceModifier.padding(end = 8.dp),
                                    )
                                }
                            }
                            Spacer(modifier = GlanceModifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitQuickAddButton(
    accentProvider: ColorProvider,
    pillRes: Int,
) {
    Box(
        modifier = GlanceModifier
            .size(36.dp)
            .background(ImageProvider(pillRes))
            .clickable(
                actionStartActivity<QuickAddActivity>(
                    actionParametersOf(QuickAddActivity.KEY_IS_HABIT to true)
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_widget_plus),
            contentDescription = "Add new habit",
            modifier = GlanceModifier.size(18.dp),
            colorFilter = ColorFilter.tint(accentProvider),
        )
    }
}

@Composable
private fun HabitExpandButton(
    primaryText: ColorProvider,
    pillRes: Int,
) {
    Box(
        modifier = GlanceModifier
            .size(36.dp)
            .background(ImageProvider(pillRes))
            .clickable(actionRunCallback<ToggleMinimizeHabitWidgetAction>()),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_widget_expand),
            contentDescription = "Maximize habit widget",
            modifier = GlanceModifier.size(18.dp),
            colorFilter = ColorFilter.tint(primaryText),
        )
    }
}

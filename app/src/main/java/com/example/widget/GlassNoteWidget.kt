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
import com.example.data.local.TodoTaskEntity
import com.example.data.local.WidgetPreferences
import com.example.data.repository.TaskRepository
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.TaskTag
import com.example.model.WidgetCornerStyle
import com.example.ui.celebration.CelebrationOverlayActivity
import com.example.ui.quickadd.QuickAddActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GlassNoteWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = TaskRepository.getInstance(context)
        val initialTasks = withContext(Dispatchers.IO) {
            runCatching { repository.getAllTasksOnce() }.getOrDefault(emptyList())
        }
        val initialPrefs = withContext(Dispatchers.IO) {
            runCatching { repository.getPreferencesOnce() }.getOrDefault(WidgetPreferences())
        }

        provideContent {
            val widgetPrefs = currentState<Preferences>()
            val revision = widgetPrefs[KEY_SYNC_REVISION] ?: 0L
            val tasks by repository.tasksFlow.collectAsState(initial = initialTasks)
            val prefs by repository.preferencesFlow.collectAsState(initial = initialPrefs)

            GlassNoteWidgetContent(
                tasks = tasks,
                preferences = prefs,
                syncRevision = revision,
            )
        }
    }

    companion object {
        val KEY_SYNC_REVISION = longPreferencesKey("widget_sync_revision")
    }
}

@Composable
private fun GlassNoteWidgetContent(
    tasks: List<TodoTaskEntity>,
    preferences: WidgetPreferences,
    @Suppress("UNUSED_PARAMETER") syncRevision: Long,
) {
    val size = LocalSize.current
    val theme = preferences.themePreset
    val activeCount = tasks.count { !it.isCompleted }
    val visibleTasks = if (preferences.showCompletedInWidget) {
        tasks
    } else {
        tasks.filter { !it.isCompleted }
    }

    val isLightMode = preferences.isLightMode
    val renderMinimized = preferences.isWidgetMinimized || size.height < 98.dp

    if (renderMinimized) {
        MinimizedGlassWidgetStack(
            theme = theme,
            isLightMode = isLightMode,
            transparencyPercent = preferences.widgetTransparency,
            cornerStyle = preferences.minimizedCornerStyle,
            strikeoutStyle = preferences.strikeoutStyle,
            celebrationEnabled = preferences.completionCelebrationEnabled,
            widgetWidth = size.width,
            tasks = visibleTasks,
            isManuallyMinimized = preferences.isWidgetMinimized,
        )
    } else {
        ExpandedGlassWidgetCard(
            theme = theme,
            isLightMode = isLightMode,
            transparencyPercent = preferences.widgetTransparency,
            cornerStyle = preferences.expandedCornerStyle,
            strikeoutStyle = preferences.strikeoutStyle,
            celebrationEnabled = preferences.completionCelebrationEnabled,
            widgetWidth = size.width,
            tasks = visibleTasks,
            activeCount = activeCount,
            isWide = size.width >= 250.dp,
        )
    }
}

@Composable
private fun MinimizedGlassWidgetStack(
    theme: GlassThemePreset,
    isLightMode: Boolean,
    transparencyPercent: Int,
    cornerStyle: WidgetCornerStyle,
    strikeoutStyle: StrikeoutStyle,
    celebrationEnabled: Boolean,
    widgetWidth: Dp,
    tasks: List<TodoTaskEntity>,
    isManuallyMinimized: Boolean,
) {
    val primaryText = ColorProvider(if (isLightMode) Color(0xFF0F172A) else Color(0xFFF8FAFC))
    val doneText = ColorProvider(if (isLightMode) Color(0xFF64748B) else Color(0xFF94A3B8))
    val mutedText = ColorProvider(if (isLightMode) Color(0xFF475569) else Color(0xFFCBD5E1))
    val uncheckedColor = if (isLightMode) Color(0xCC475569) else Color(0xCC94A3B8)
    val accentColor = theme.accentColor(isLightMode)
    val accentProvider = ColorProvider(accentColor)
    val fillRes = GlassThemePreset.widgetFillRes(cornerStyle, transparencyPercent, isLightMode)
    val frameRes = theme.widgetFrameRes(cornerStyle)
    val iconPillRes = GlassThemePreset.widgetIconPillRes(isLightMode)

    if (tasks.isEmpty()) {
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
                            .clickable(actionStartActivity<QuickAddActivity>()),
                    ) {
                        Text(
                            text = "No tasks yet",
                            style = TextStyle(
                                color = primaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                        Text(
                            text = "Tap + to add",
                            style = TextStyle(
                                color = mutedText,
                                fontSize = 11.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    MinimizedQuickAddButton(accentProvider = accentProvider, pillRes = iconPillRes)
                    if (isManuallyMinimized) {
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        MinimizedExpandButton(primaryText = primaryText, pillRes = iconPillRes)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        itemsIndexed(
            items = tasks,
            itemId = { _, task -> task.id },
        ) { index, task ->
            val checkTint = if (task.isCompleted) {
                accentProvider
            } else {
                ColorProvider(uncheckedColor)
            }
            val buttonOverhead = if (index == 0) {
                if (isManuallyMinimized) 86.dp else 44.dp
            } else {
                0.dp
            }
            val hasTag = task.tag != TaskTag.NONE
            val tagColor = task.tag.displayColor(isLightMode)
            val tagOverhead = if (hasTag) 9.dp else 0.dp
            val maxTextWidth = (widgetWidth - 68.dp - buttonOverhead - tagOverhead).coerceAtLeast(80.dp)
            val strikeProvider = if (hasTag) ColorProvider(tagColor) else accentProvider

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
                        val checkAction = if (!task.isCompleted && celebrationEnabled) {
                            actionStartActivity<CelebrationOverlayActivity>(
                                actionParametersOf(CelebrationOverlayActivity.KEY_TASK_ID to task.id)
                            )
                        } else {
                            actionRunCallback<ToggleTaskAction>(
                                actionParametersOf(ToggleTaskAction.KEY_TASK_ID to task.id)
                            )
                        }
                        Box(
                            modifier = GlanceModifier
                                .size(38.dp)
                                .clickable(checkAction),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                provider = ImageProvider(
                                    if (task.isCompleted) R.drawable.ic_widget_check_on
                                    else R.drawable.ic_widget_check_off
                                ),
                                contentDescription = "Toggle task completion",
                                modifier = GlanceModifier.size(20.dp),
                                colorFilter = ColorFilter.tint(checkTint),
                            )
                        }

                        Spacer(modifier = GlanceModifier.width(4.dp))

                        if (hasTag) {
                            Box(
                                modifier = GlanceModifier
                                    .width(3.dp)
                                    .height(16.dp)
                                    .background(tagColor)
                                    .cornerRadius(1.5.dp),
                                content = {},
                            )
                            Spacer(modifier = GlanceModifier.width(6.dp))
                        }

                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .clickable(
                                    actionStartActivity<QuickAddActivity>(
                                        actionParametersOf(QuickAddActivity.KEY_TASK_ID to task.id)
                                    )
                                )
                                .padding(end = 6.dp, top = 4.dp, bottom = 4.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            WidgetTaskTitleText(
                                title = task.title,
                                isCompleted = task.isCompleted,
                                strikeoutStyle = strikeoutStyle,
                                textColor = if (task.isCompleted) doneText else primaryText,
                                accentProvider = strikeProvider,
                                fontSize = 14.sp,
                                maxWidthDp = maxTextWidth,
                            )
                        }

                        if (index == 0) {
                            Spacer(modifier = GlanceModifier.width(4.dp))
                            MinimizedQuickAddButton(accentProvider = accentProvider, pillRes = iconPillRes)
                            if (isManuallyMinimized) {
                                Spacer(modifier = GlanceModifier.width(6.dp))
                                MinimizedExpandButton(primaryText = primaryText, pillRes = iconPillRes)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimizedQuickAddButton(
    accentProvider: ColorProvider,
    pillRes: Int,
) {
    Box(
        modifier = GlanceModifier
            .size(36.dp)
            .background(ImageProvider(pillRes))
            .clickable(actionStartActivity<QuickAddActivity>()),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_widget_plus),
            contentDescription = "Add new task",
            modifier = GlanceModifier.size(18.dp),
            colorFilter = ColorFilter.tint(accentProvider),
        )
    }
}

@Composable
private fun MinimizedExpandButton(
    primaryText: ColorProvider,
    pillRes: Int,
) {
    Box(
        modifier = GlanceModifier
            .size(36.dp)
            .background(ImageProvider(pillRes))
            .clickable(actionRunCallback<ToggleMinimizeWidgetAction>()),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_widget_expand),
            contentDescription = "Maximize widget",
            modifier = GlanceModifier.size(18.dp),
            colorFilter = ColorFilter.tint(primaryText),
        )
    }
}

@Composable
private fun ExpandedGlassWidgetCard(
    theme: GlassThemePreset,
    isLightMode: Boolean,
    transparencyPercent: Int,
    cornerStyle: WidgetCornerStyle,
    strikeoutStyle: StrikeoutStyle,
    celebrationEnabled: Boolean,
    widgetWidth: Dp,
    tasks: List<TodoTaskEntity>,
    activeCount: Int,
    isWide: Boolean,
) {
    val primaryText = ColorProvider(if (isLightMode) Color(0xFF0F172A) else Color(0xFFF8FAFC))
    val mutedText = ColorProvider(if (isLightMode) Color(0xFF475569) else Color(0xFFCBD5E1))
    val accentProvider = ColorProvider(theme.accentColor(isLightMode))

    val fillRes = GlassThemePreset.widgetFillRes(cornerStyle, transparencyPercent, isLightMode)
    val frameRes = theme.widgetFrameRes(cornerStyle)
    val addBarRes = GlassThemePreset.widgetAddBarRes(cornerStyle, isLightMode)
    val itemRes = GlassThemePreset.widgetItemRes(cornerStyle, isLightMode)
    val iconPillRes = GlassThemePreset.widgetIconPillRes(isLightMode)
    val maxRowTextWidth = (widgetWidth - 88.dp).coerceAtLeast(100.dp)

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
                        .clickable(actionStartActivity<QuickAddActivity>())
                        .padding(horizontal = if (isWide) 10.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_plus),
                        contentDescription = "Add new task",
                        modifier = GlanceModifier.size(16.dp),
                        colorFilter = ColorFilter.tint(accentProvider),
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Text(
                        text = if (isWide) "Add a task…" else "Add note…",
                        style = TextStyle(
                            color = mutedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight(),
                    )
                    if (isWide) {
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        Text(
                            text = if (activeCount == 0) "ALL CLEAR" else "$activeCount LEFT",
                            style = TextStyle(
                                color = accentProvider,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    } else if (activeCount > 0) {
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Text(
                            text = "$activeCount",
                            style = TextStyle(
                                color = accentProvider,
                                fontSize = 11.sp,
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
                        .clickable(actionRunCallback<ToggleMinimizeWidgetAction>()),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_collapse),
                        contentDescription = "Minimize widget",
                        modifier = GlanceModifier.size(18.dp),
                        colorFilter = ColorFilter.tint(mutedText),
                    )
                }

                Spacer(modifier = GlanceModifier.width(6.dp))

                Box(
                    modifier = GlanceModifier
                        .size(36.dp)
                        .background(ImageProvider(iconPillRes))
                        .clickable(actionStartActivity<MainActivity>()),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_open_app),
                        contentDescription = "Open Tasks",
                        modifier = GlanceModifier.size(15.dp),
                        colorFilter = ColorFilter.tint(mutedText),
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (tasks.isEmpty()) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .background(ImageProvider(itemRes))
                        .clickable(actionStartActivity<QuickAddActivity>())
                        .padding(14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Your slate is clear",
                            style = TextStyle(
                                color = primaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                        )
                        Spacer(modifier = GlanceModifier.height(3.dp))
                        Text(
                            text = "Tap above to add a note",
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
                        items = tasks,
                        itemId = { task -> task.id },
                    ) { task ->
                        WidgetTaskRow(
                            task = task,
                            theme = theme,
                            isLightMode = isLightMode,
                            itemRes = itemRes,
                            strikeoutStyle = strikeoutStyle,
                            celebrationEnabled = celebrationEnabled,
                            maxTextWidth = maxRowTextWidth,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetTaskRow(
    task: TodoTaskEntity,
    theme: GlassThemePreset,
    isLightMode: Boolean,
    itemRes: Int,
    strikeoutStyle: StrikeoutStyle,
    celebrationEnabled: Boolean,
    maxTextWidth: Dp,
) {
    val activeText = ColorProvider(if (isLightMode) Color(0xFF0F172A) else Color(0xFFF8FAFC))
    val doneText = ColorProvider(if (isLightMode) Color(0xFF64748B) else Color(0xFF94A3B8))
    val accentProvider = ColorProvider(theme.accentColor(isLightMode))
    val checkTint = if (task.isCompleted) {
        accentProvider
    } else {
        ColorProvider(if (isLightMode) Color(0xCC475569) else Color(0xCC94A3B8))
    }

    val hasTag = task.tag != TaskTag.NONE
    val tagColor = task.tag.displayColor(isLightMode)
    val strikeProvider = if (hasTag) ColorProvider(tagColor) else accentProvider
    val effectiveMaxTextWidth = if (hasTag) (maxTextWidth - 9.dp).coerceAtLeast(80.dp) else maxTextWidth
    val checkAction = if (!task.isCompleted && celebrationEnabled) {
        actionStartActivity<CelebrationOverlayActivity>(
            actionParametersOf(CelebrationOverlayActivity.KEY_TASK_ID to task.id)
        )
    } else {
        actionRunCallback<ToggleTaskAction>(
            actionParametersOf(ToggleTaskAction.KEY_TASK_ID to task.id)
        )
    }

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
                    .clickable(checkAction),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    provider = ImageProvider(
                        if (task.isCompleted) R.drawable.ic_widget_check_on
                        else R.drawable.ic_widget_check_off
                    ),
                    contentDescription = "Toggle task completion",
                    modifier = GlanceModifier.size(20.dp),
                    colorFilter = ColorFilter.tint(checkTint),
                )
            }

            if (hasTag) {
                Box(
                    modifier = GlanceModifier
                        .width(3.dp)
                        .height(16.dp)
                        .background(tagColor)
                        .cornerRadius(1.5.dp),
                    content = {},
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
            }

            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(
                        actionStartActivity<QuickAddActivity>(
                            actionParametersOf(QuickAddActivity.KEY_TASK_ID to task.id)
                        )
                    )
                    .padding(start = 4.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                WidgetTaskTitleText(
                    title = task.title,
                    isCompleted = task.isCompleted,
                    strikeoutStyle = strikeoutStyle,
                    textColor = if (task.isCompleted) doneText else activeText,
                    accentProvider = strikeProvider,
                    fontSize = 13.sp,
                    maxWidthDp = effectiveMaxTextWidth,
                )
            }
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
    }
}

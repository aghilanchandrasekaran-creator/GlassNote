package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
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
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.R
import com.example.data.local.TodoTaskEntity
import com.example.data.local.WidgetPreferences
import com.example.data.repository.TaskRepository
import com.example.model.GlassThemePreset
import com.example.ui.quickadd.QuickAddActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GlassNoteWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = TaskRepository.getInstance(context)
        val initialTasks = withContext(Dispatchers.IO) { repository.getAllTasksOnce() }
        val initialPrefs = withContext(Dispatchers.IO) { repository.getPreferencesOnce() }

        provideContent {
            // Observe revision so updateAppWidgetState + update() always refreshes RemoteViews.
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

    val renderMinimized = preferences.isWidgetMinimized || size.height < 98.dp

    if (renderMinimized) {
        MinimizedGlassWidgetStack(
            theme = theme,
            tasks = visibleTasks,
            isManuallyMinimized = preferences.isWidgetMinimized,
        )
    } else {
        ExpandedGlassWidgetCard(
            theme = theme,
            tasks = visibleTasks,
            activeCount = activeCount,
            isWide = size.width >= 260.dp,
            showFooterAddBar = size.height >= 176.dp,
        )
    }
}

@Composable
private fun MinimizedGlassWidgetStack(
    theme: GlassThemePreset,
    tasks: List<TodoTaskEntity>,
    isManuallyMinimized: Boolean,
) {
    val primaryText = ColorProvider(Color(0xFFF8FAFC))
    val doneText = ColorProvider(Color(0xFF7D899C))
    val mutedText = ColorProvider(Color(0xFF94A3B8))
    val accentProvider = ColorProvider(theme.accentColor)

    if (tasks.isEmpty()) {
        Box(
            modifier = GlanceModifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(ImageProvider(theme.widgetBackgroundRes))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = GlanceModifier
                        .width(4.dp)
                        .height(22.dp)
                        .background(theme.accentColor)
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
                MinimizedQuickAddButton(accentProvider = accentProvider)
                if (isManuallyMinimized) {
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    MinimizedExpandButton(primaryText = primaryText)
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
                ColorProvider(Color(0xCC94A3B8))
            }

            Column(modifier = GlanceModifier.fillMaxWidth()) {
                if (index > 0) {
                    Spacer(modifier = GlanceModifier.height(8.dp))
                }
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .background(ImageProvider(theme.widgetBackgroundRes))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Direct strike-off checkbox on every notification-style bar
                    Box(
                        modifier = GlanceModifier
                            .size(38.dp)
                            .clickable(
                                actionRunCallback<ToggleTaskAction>(
                                    actionParametersOf(ToggleTaskAction.KEY_TASK_ID to task.id)
                                )
                            ),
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

                    // Task text (tap to edit directly over home screen)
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
                        Text(
                            text = task.title,
                            style = TextStyle(
                                color = if (task.isCompleted) doneText else primaryText,
                                fontSize = 14.sp,
                                fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            maxLines = 1,
                        )
                    }

                    // Keep + and expand controls cleanly on the top notification bar
                    if (index == 0) {
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        MinimizedQuickAddButton(accentProvider = accentProvider)
                        if (isManuallyMinimized) {
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            MinimizedExpandButton(primaryText = primaryText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimizedQuickAddButton(accentProvider: ColorProvider) {
    Box(
        modifier = GlanceModifier
            .size(36.dp)
            .background(ImageProvider(R.drawable.widget_icon_pill))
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
private fun MinimizedExpandButton(primaryText: ColorProvider) {
    Box(
        modifier = GlanceModifier
            .size(36.dp)
            .background(ImageProvider(R.drawable.widget_icon_pill))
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
    tasks: List<TodoTaskEntity>,
    activeCount: Int,
    isWide: Boolean,
    showFooterAddBar: Boolean,
) {
    val primaryText = ColorProvider(Color(0xFFF8FAFC))
    val mutedText = ColorProvider(Color(0xFF94A3B8))
    val accentProvider = ColorProvider(theme.accentColor)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(theme.widgetBackgroundRes))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        // Clean non-overlapping Header Row
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .width(4.dp)
                    .height(26.dp)
                    .background(theme.accentColor)
                    .cornerRadius(2.dp),
                content = {},
            )
            Spacer(modifier = GlanceModifier.width(10.dp))

            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity<MainActivity>()),
            ) {
                Text(
                    text = "GlassNote",
                    style = TextStyle(
                        color = primaryText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = if (activeCount == 0) "ALL CLEAR" else "$activeCount LEFT",
                    style = TextStyle(
                        color = accentProvider,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Minimize toggle button
            Box(
                modifier = GlanceModifier
                    .size(34.dp)
                    .background(ImageProvider(R.drawable.widget_icon_pill))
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

            // Quick-Add button
            Box(
                modifier = GlanceModifier
                    .size(34.dp)
                    .background(ImageProvider(R.drawable.widget_icon_pill))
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

            if (isWide) {
                Spacer(modifier = GlanceModifier.width(6.dp))
                Box(
                    modifier = GlanceModifier
                        .size(34.dp)
                        .background(ImageProvider(R.drawable.widget_icon_pill))
                        .clickable(actionStartActivity<MainActivity>()),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_open_app),
                        contentDescription = "Open GlassNote",
                        modifier = GlanceModifier.size(15.dp),
                        colorFilter = ColorFilter.tint(mutedText),
                    )
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        // Task list or calm empty state
        if (tasks.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
                    .background(ImageProvider(R.drawable.widget_item_glass))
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
                        text = "Tap + to add a note",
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
                    )
                }
            }
        }

        if (showFooterAddBar) {
            Spacer(modifier = GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(ImageProvider(R.drawable.widget_add_bar_glass))
                    .clickable(actionStartActivity<QuickAddActivity>())
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_plus),
                    contentDescription = null,
                    modifier = GlanceModifier.size(16.dp),
                    colorFilter = ColorFilter.tint(accentProvider),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = "Add a task…",
                    style = TextStyle(
                        color = mutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun WidgetTaskRow(
    task: TodoTaskEntity,
    theme: GlassThemePreset,
) {
    val activeText = ColorProvider(Color(0xFFF8FAFC))
    val doneText = ColorProvider(Color(0xFF7D899C))
    val checkTint = if (task.isCompleted) {
        ColorProvider(theme.accentColor)
    } else {
        ColorProvider(Color(0xCC94A3B8))
    }

    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ImageProvider(R.drawable.widget_item_glass))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Dedicated 38dp checkbox tap zone to strike out / toggle task directly
            Box(
                modifier = GlanceModifier
                    .size(38.dp)
                    .clickable(
                        actionRunCallback<ToggleTaskAction>(
                            actionParametersOf(ToggleTaskAction.KEY_TASK_ID to task.id)
                        )
                    ),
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

            // Dedicated text tap zone to open translucent Quick-Edit overlay over home screen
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
                Text(
                    text = task.title,
                    style = TextStyle(
                        color = if (task.isCompleted) doneText else activeText,
                        fontSize = 13.sp,
                        fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    maxLines = 2,
                )
            }
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
    }
}

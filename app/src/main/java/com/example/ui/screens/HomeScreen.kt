package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlassThemePreset
import com.example.ui.components.FloatingQuickAddDock
import com.example.ui.components.LiveWidgetPreviewCard
import com.example.ui.components.TaskItemCard
import com.example.ui.components.ThemePresetStrip
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GlassNoteUiState
import com.example.widget.GlassNoteWidgetReceiver
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    uiState: GlassNoteUiState,
    onAddTask: (String) -> Unit,
    onToggleTask: (Long) -> Unit,
    onEditTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onClearCompleted: () -> Unit,
    onSelectTheme: (GlassThemePreset) -> Unit,
    onToggleWidgetMinimized: () -> Unit,
    onToggleShowCompletedInWidget: (Boolean) -> Unit,
    onLaunchQuickAddOverlay: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var draftTask by remember { mutableStateOf("") }

    val activePreset = uiState.preferences.themePreset
    val animatedGlow by animateColorAsState(
        targetValue = activePreset.accentGlowColor,
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "ambient_glow",
    )
    val animatedAccent by animateColorAsState(
        targetValue = activePreset.accentColor,
        label = "screen_accent",
    )

    Scaffold(
        containerColor = ObsidianBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 84.dp),
            )
        },
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBackground),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Subtle ambient radial glass aura matching selected sticky-note color
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(animatedGlow, Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.08f),
                        radius = size.maxDimension * 0.55f,
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.25f, size.height * 0.08f),
                )
            }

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
                            color = TextPrimary,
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
                            .background(GlassSurface)
                            .border(1.dp, activePreset.borderColor, RoundedCornerShape(16.dp))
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
                            color = TextPrimary,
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
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            LiveWidgetPreviewCard(
                                theme = activePreset,
                                tasks = uiState.tasks,
                                isMinimized = uiState.preferences.isWidgetMinimized,
                                showCompletedInWidget = uiState.preferences.showCompletedInWidget,
                                onToggleMinimized = onToggleWidgetMinimized,
                                onToggleTask = onToggleTask,
                                onEditTask = onEditTask,
                                onQuickAddClick = onLaunchQuickAddOverlay,
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlassSurface)
                                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(16.dp))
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
                                    color = TextSecondary,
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
                                        checkedThumbColor = activePreset.badgeTextColor,
                                        checkedTrackColor = animatedAccent,
                                        uncheckedThumbColor = TextSecondary,
                                        uncheckedTrackColor = Color(0x26FFFFFF),
                                        uncheckedBorderColor = GlassBorderSubtle,
                                    ),
                                    modifier = Modifier.testTag("toggle_show_completed_chip"),
                                )
                            }
                        }
                    }

                    // Theme Swatch Strip with clear vertical breathing room
                    item(key = "theme_strip") {
                        Spacer(modifier = Modifier.height(22.dp))
                        Text(
                            text = "STICKY THEME",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 22.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        ThemePresetStrip(
                            selectedTheme = activePreset,
                            onSelectTheme = onSelectTheme,
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    // Checklist Section Header
                    item(key = "tasks_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "CHECKLIST",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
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
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    // Empty State or Task Items
                    if (uiState.isLoaded && uiState.tasks.isEmpty()) {
                        item(key = "empty_state") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(GlassSurface)
                                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(22.dp))
                                    .padding(vertical = 30.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(activePreset.accentGlowColor),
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
                                    color = TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Jot a note below or pin GlassNote to your home screen for instant check-offs.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                )
                            }
                        }
                    } else {
                        items(
                            items = uiState.tasks,
                            key = { task -> task.id },
                        ) { task ->
                            TaskItemCard(
                                task = task,
                                accentColor = animatedAccent,
                                onToggle = { onToggleTask(task.id) },
                                onEdit = { onEditTask(task.id) },
                                onDelete = { onDeleteTask(task.id) },
                                modifier = Modifier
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
                        .background(ObsidianBackground)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    FloatingQuickAddDock(
                        text = draftTask,
                        onTextChange = { draftTask = it },
                        onSubmit = {
                            if (draftTask.isNotBlank()) {
                                onAddTask(draftTask)
                                draftTask = ""
                            }
                        },
                        activePreset = activePreset,
                    )
                }
            }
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

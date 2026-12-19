package com.example.ui.quickadd

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.glance.action.ActionParameters
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.WidgetPreferences
import com.example.data.repository.HabitRepository
import com.example.data.repository.TaskRepository
import com.example.model.GlassThemePreset
import com.example.model.TaskTag
import com.example.model.WidgetCornerStyle
import com.example.ui.components.TaskTagSelectorRow
import com.example.ui.theme.GlassNoteTheme
import com.example.ui.theme.glass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class QuickAddActivity : ComponentActivity() {

    private var editTaskIdState = mutableLongStateOf(-1L)
    private var isHabitModeState = mutableStateOf(false)
    private var editHabitIdState = mutableLongStateOf(-1L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
        WindowCompat.setDecorFitsSystemWindows(window, false)
        applyIntent(intent)

        val repository = TaskRepository.getInstance(applicationContext)
        val habitRepository = HabitRepository.getInstance(applicationContext)

        setContent {
            val prefs by repository.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = WidgetPreferences()
            )
            val scope = rememberCoroutineScope()
            val isHabitMode = isHabitModeState.value
            val editTaskId = editTaskIdState.longValue
            val editHabitId = editHabitIdState.longValue

            var initialTitle by remember(isHabitMode, editTaskId, editHabitId) { mutableStateOf("") }
            var initialCompleted by remember(isHabitMode, editTaskId, editHabitId) { mutableStateOf(false) }
            var initialTag by remember(isHabitMode, editTaskId, editHabitId) { mutableStateOf(TaskTag.NONE) }
            var loaded by remember(isHabitMode, editTaskId, editHabitId) {
                mutableStateOf(if (isHabitMode) editHabitId <= 0L else editTaskId <= 0L)
            }

            LaunchedEffect(isHabitMode, editTaskId, editHabitId) {
                if (isHabitMode) {
                    if (editHabitId > 0L) {
                        val existing = habitRepository.getHabitById(editHabitId)
                        initialTitle = existing?.title.orEmpty()
                        initialCompleted = habitRepository.isHabitCompletedForDate(editHabitId)
                    } else {
                        initialTitle = ""
                        initialCompleted = false
                    }
                    initialTag = TaskTag.NONE
                    loaded = true
                } else if (editTaskId > 0L) {
                    val existing = repository.getTaskById(editTaskId)
                    if (existing != null) {
                        initialTitle = existing.title
                        initialCompleted = existing.isCompleted
                        initialTag = existing.tag
                    }
                    loaded = true
                } else {
                    initialTitle = ""
                    initialCompleted = false
                    initialTag = TaskTag.NONE
                    loaded = true
                }
            }

            GlassNoteTheme(
                activePreset = prefs.themePreset,
                isLightMode = prefs.isLightMode,
            ) {
                if (loaded) {
                    HomeScreenFloatingBar(
                        isHabitMode = isHabitMode,
                        isEditMode = if (isHabitMode) editHabitId > 0L else editTaskId > 0L,
                        initialTitle = initialTitle,
                        initialCompleted = initialCompleted,
                        initialTag = initialTag,
                        activePreset = prefs.themePreset,
                        cornerStyle = prefs.expandedCornerStyle,
                        onSubmitTask = { title, isCompleted, tag ->
                            scope.launch {
                                if (isHabitMode) {
                                    if (editHabitId > 0L) {
                                        habitRepository.updateHabitTitle(editHabitId, title)
                                        val wasDone = habitRepository.isHabitCompletedForDate(editHabitId)
                                        if (wasDone != isCompleted) {
                                            habitRepository.toggleHabitForDate(editHabitId)
                                        }
                                        finishOverlay()
                                    } else if (habitRepository.addHabit(title)) {
                                        finishOverlay()
                                    }
                                } else {
                                    if (editTaskId > 0L) {
                                        repository.updateTask(editTaskId, title, isCompleted, tag)
                                        finishOverlay()
                                    } else if (repository.addTask(title, tag)) {
                                        finishOverlay()
                                    }
                                }
                            }
                        },
                        onDeleteTask = {
                            scope.launch {
                                if (isHabitMode && editHabitId > 0L) {
                                    habitRepository.deleteHabit(editHabitId)
                                } else if (!isHabitMode && editTaskId > 0L) {
                                    repository.deleteTask(editTaskId)
                                }
                                finishOverlay()
                            }
                        },
                        onDismiss = { finishOverlay() },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyIntent(intent)
    }

    private fun applyIntent(intent: Intent?) {
        val isHabit = runCatching {
            intent?.getBooleanExtra(EXTRA_IS_HABIT, false) == true ||
                intent?.extras?.getBoolean(KEY_IS_HABIT.name, false) == true
        }.getOrDefault(false)
        val habitId = extractLongExtra(intent, EXTRA_HABIT_ID, KEY_HABIT_ID.name)
        isHabitModeState.value = isHabit || habitId > 0L
        editHabitIdState.longValue = habitId
        editTaskIdState.longValue = if (isHabitModeState.value) -1L else extractEditTaskId(intent)
    }

    private fun finishOverlay() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, android.R.anim.fade_out)
    }

    private fun extractEditTaskId(intent: Intent?): Long =
        extractLongExtra(intent, EXTRA_TASK_ID, KEY_TASK_ID.name)

    private fun extractLongExtra(intent: Intent?, directKey: String, paramKey: String): Long {
        if (intent == null) return -1L
        return runCatching {
            val direct = intent.getLongExtra(directKey, -1L)
            if (direct > 0L) direct else (intent.extras?.getLong(paramKey, -1L) ?: -1L)
        }.getOrDefault(-1L)
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_HABIT_ID = "extra_habit_id"
        const val EXTRA_IS_HABIT = "extra_is_habit"
        val KEY_TASK_ID = ActionParameters.Key<Long>(EXTRA_TASK_ID)
        val KEY_HABIT_ID = ActionParameters.Key<Long>(EXTRA_HABIT_ID)
        val KEY_IS_HABIT = ActionParameters.Key<Boolean>(EXTRA_IS_HABIT)
    }
}

@Composable
private fun HomeScreenFloatingBar(
    isHabitMode: Boolean,
    isEditMode: Boolean,
    initialTitle: String,
    initialCompleted: Boolean,
    initialTag: TaskTag,
    activePreset: GlassThemePreset,
    cornerStyle: WidgetCornerStyle,
    onSubmitTask: (String, Boolean, TaskTag) -> Unit,
    onDeleteTask: () -> Unit,
    onDismiss: () -> Unit,
) {
    var fieldValue by remember(initialTitle, isEditMode) {
        mutableStateOf(
            TextFieldValue(
                text = initialTitle,
                selection = TextRange(initialTitle.length),
            )
        )
    }
    var isCompleted by remember(initialCompleted, isEditMode) {
        mutableStateOf(initialCompleted)
    }
    var selectedTag by remember(initialTag, isEditMode) {
        mutableStateOf(initialTag)
    }
    var entered by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val barOffsetY by animateFloatAsState(
        targetValue = if (entered) 0f else 48f,
        animationSpec = spring(
            dampingRatio = 0.85f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "floating_bar_offset",
    )
    val barAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        label = "floating_bar_alpha",
    )

    val palette = MaterialTheme.glass
    val animatedBorder by animateColorAsState(
        targetValue = activePreset.borderColor(palette.isLight),
        label = "quick_add_border",
    )
    val animatedAccent by animateColorAsState(
        targetValue = activePreset.accentColor(palette.isLight),
        label = "quick_add_accent",
    )
    val animatedGlass by animateColorAsState(
        targetValue = activePreset.glassFillColor(palette.isLight).copy(alpha = 0.95f),
        label = "quick_add_glass",
    )
    val activeTagColor by animateColorAsState(
        targetValue = if (selectedTag != TaskTag.NONE) {
            selectedTag.displayColor(palette.isLight)
        } else {
            animatedAccent
        },
        label = "quick_add_tag_color",
    )

    LaunchedEffect(Unit) {
        entered = true
        delay(60)
        runCatching { focusRequester.requestFocus() }
        keyboardController?.show()
    }

    // Transparent full-screen scrim; tapping outside on the home screen dismisses immediately.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val shape = RoundedCornerShape(cornerStyle.outerCornerDp.coerceIn(8.dp, 24.dp))
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = barOffsetY
                    alpha = barAlpha
                }
                .clip(shape)
                .background(animatedGlass)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            animatedAccent.copy(alpha = 0.14f),
                            Color.Transparent,
                        )
                    )
                )
                .border(width = 1.4.dp, color = animatedBorder, shape = shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            if (isEditMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isCompleted) animatedAccent.copy(alpha = 0.18f) else palette.pillBackground
                            )
                            .border(
                                width = 1.dp,
                                color = if (isCompleted) animatedBorder else palette.pillBorder,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .clickable { isCompleted = !isCompleted }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("quick_edit_toggle_done"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_ui_check),
                            contentDescription = null,
                            tint = if (isCompleted) animatedAccent else palette.textSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCompleted) "Completed" else "Mark done",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCompleted) animatedAccent else palette.textSecondary,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDeleteTask,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quick_edit_delete_button"),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_ui_delete_outline),
                                contentDescription = stringResource(R.string.cd_delete_task),
                                tint = palette.danger,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quick_add_close_button"),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_ui_close),
                                contentDescription = stringResource(R.string.action_cancel),
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            if (!isHabitMode) {
                TaskTagSelectorRow(
                    selectedTag = selectedTag,
                    onSelectTag = { selectedTag = it },
                    testTagPrefix = "quick_add_tag",
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }

            // Compact inline-style glass input bar floating right above keyboard
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(activeTagColor),
                )
                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 10.dp),
                ) {
                    if (fieldValue.text.isEmpty()) {
                        Text(
                            text = stringResource(
                                if (isHabitMode) R.string.habit_add_hint else R.string.quick_add_hint
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textMuted,
                        )
                    }
                    BasicTextField(
                        value = fieldValue,
                        onValueChange = { fieldValue = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
                        cursorBrush = SolidColor(activeTagColor),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (fieldValue.text.isNotBlank()) {
                                    onSubmitTask(fieldValue.text, isCompleted, selectedTag)
                                }
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("quick_add_input"),
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val canSubmit = fieldValue.text.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (canSubmit) animatedAccent else animatedAccent.copy(alpha = 0.22f)
                        )
                        .clickable(enabled = canSubmit) {
                            onSubmitTask(fieldValue.text, isCompleted, selectedTag)
                        }
                        .testTag("quick_add_submit_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(
                            if (isEditMode) R.drawable.ic_ui_check else R.drawable.ic_ui_add
                        ),
                        contentDescription = stringResource(
                            if (isEditMode) R.string.action_save else R.string.action_add
                        ),
                        tint = if (canSubmit) activePreset.badgeTextColor(palette.isLight) else palette.textMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

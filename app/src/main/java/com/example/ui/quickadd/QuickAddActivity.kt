package com.example.ui.quickadd

import android.content.Intent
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.glance.action.ActionParameters
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.WidgetPreferences
import com.example.data.repository.TaskRepository
import com.example.model.GlassThemePreset
import com.example.ui.theme.DangerRose
import com.example.ui.theme.GlassNoteTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class QuickAddActivity : ComponentActivity() {

    private var editTaskIdState = mutableLongStateOf(-1L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        editTaskIdState.longValue = extractEditTaskId(intent)

        val repository = TaskRepository.getInstance(applicationContext)

        setContent {
            val prefs by repository.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = WidgetPreferences()
            )
            val scope = rememberCoroutineScope()
            val editTaskId = editTaskIdState.longValue

            var initialTitle by remember(editTaskId) { mutableStateOf("") }
            var initialCompleted by remember(editTaskId) { mutableStateOf(false) }
            var loaded by remember(editTaskId) { mutableStateOf(editTaskId <= 0L) }

            LaunchedEffect(editTaskId) {
                if (editTaskId > 0L) {
                    val existing = repository.getTaskById(editTaskId)
                    if (existing != null) {
                        initialTitle = existing.title
                        initialCompleted = existing.isCompleted
                    }
                    loaded = true
                } else {
                    initialTitle = ""
                    initialCompleted = false
                    loaded = true
                }
            }

            GlassNoteTheme(activePreset = prefs.themePreset) {
                if (loaded) {
                    QuickAddOverlayContent(
                        isEditMode = editTaskId > 0L,
                        initialTitle = initialTitle,
                        initialCompleted = initialCompleted,
                        activePreset = prefs.themePreset,
                        onSelectTheme = { preset ->
                            scope.launch { repository.setTheme(preset) }
                        },
                        onSubmitTask = { title, isCompleted ->
                            scope.launch {
                                if (editTaskId > 0L) {
                                    repository.updateTask(editTaskId, title, isCompleted)
                                    finish()
                                } else if (repository.addTask(title)) {
                                    finish()
                                }
                            }
                        },
                        onDeleteTask = {
                            scope.launch {
                                if (editTaskId > 0L) {
                                    repository.deleteTask(editTaskId)
                                }
                                finish()
                            }
                        },
                        onDismiss = { finish() },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        editTaskIdState.longValue = extractEditTaskId(intent)
    }

    private fun extractEditTaskId(intent: Intent?): Long {
        if (intent == null) return -1L
        val direct = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (direct > 0L) return direct
        return intent.extras?.getLong(KEY_TASK_ID.name, -1L) ?: -1L
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        val KEY_TASK_ID = ActionParameters.Key<Long>(EXTRA_TASK_ID)
    }
}

@Composable
private fun QuickAddOverlayContent(
    isEditMode: Boolean,
    initialTitle: String,
    initialCompleted: Boolean,
    activePreset: GlassThemePreset,
    onSelectTheme: (GlassThemePreset) -> Unit,
    onSubmitTask: (String, Boolean) -> Unit,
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
    var entered by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val cardScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "quick_add_scale",
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        label = "quick_add_alpha",
    )

    val animatedBorder by animateColorAsState(
        targetValue = activePreset.borderColor,
        label = "quick_add_border",
    )
    val animatedAccent by animateColorAsState(
        targetValue = activePreset.accentColor,
        label = "quick_add_accent",
    )
    val animatedGlass by animateColorAsState(
        targetValue = activePreset.glassFillColor.copy(alpha = 0.94f),
        label = "quick_add_glass",
    )

    LaunchedEffect(Unit) {
        entered = true
        delay(80)
        runCatching { focusRequester.requestFocus() }
        keyboardController?.show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        val shape = RoundedCornerShape(24.dp)
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = cardScale
                    scaleY = cardScale
                    alpha = cardAlpha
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
                .border(width = 1.5.dp, color = animatedBorder, shape = shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(18.dp)
                        .clip(CircleShape)
                        .background(animatedAccent),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(
                        if (isEditMode) R.string.quick_edit_title else R.string.quick_add_title
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                if (isEditMode) {
                    IconButton(
                        onClick = onDeleteTask,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quick_edit_delete_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_task),
                            tint = DangerRose,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("quick_add_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_cancel),
                        tint = TextSecondary,
                    )
                }
            }

            // Compact sticky-note theme accent dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "THEME",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
                GlassThemePreset.entries.forEach { preset ->
                    val isSelected = preset == activePreset
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(preset.accentColor.copy(alpha = if (isSelected) 1f else 0.35f))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) TextPrimary else Color.Transparent,
                                shape = CircleShape,
                            )
                            .clickable { onSelectTheme(preset) }
                            .testTag("quick_add_theme_${preset.id}"),
                    )
                }
            }

            // Frosted inner input box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x18FFFFFF))
                    .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                if (fieldValue.text.isEmpty()) {
                    Text(
                        text = stringResource(R.string.quick_add_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted,
                    )
                }
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { fieldValue = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                    cursorBrush = SolidColor(animatedAccent),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (fieldValue.text.isNotBlank()) {
                                onSubmitTask(fieldValue.text, isCompleted)
                            }
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("quick_add_input"),
                )
            }

            if (isEditMode) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCompleted) animatedAccent.copy(alpha = 0.16f) else Color(0x14FFFFFF)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isCompleted) animatedBorder else Color(0x24FFFFFF),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable { isCompleted = !isCompleted }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("quick_edit_toggle_done"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (isCompleted) animatedAccent else Color.Transparent)
                            .border(
                                width = 1.5.dp,
                                color = if (isCompleted) animatedAccent else TextSecondary,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = activePreset.badgeTextColor,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isCompleted) "Marked as done" else "Mark as done",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCompleted) animatedAccent else TextSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("quick_add_cancel_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = TextSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                val canSubmit = fieldValue.text.isNotBlank()
                Button(
                    onClick = { onSubmitTask(fieldValue.text, isCompleted) },
                    enabled = canSubmit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = animatedAccent,
                        contentColor = activePreset.badgeTextColor,
                        disabledContainerColor = animatedAccent.copy(alpha = 0.28f),
                        disabledContentColor = TextMuted,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("quick_add_submit_button"),
                ) {
                    Icon(
                        imageVector = if (isEditMode) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (isEditMode) R.string.action_save else R.string.action_add
                        ),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

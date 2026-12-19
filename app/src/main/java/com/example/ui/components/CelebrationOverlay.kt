package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlassThemePreset
import com.example.model.TaskTag
import com.example.ui.theme.glass
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

data class CelebrationEvent(
    val eventId: Long,
    val taskTitle: String,
    val tag: TaskTag,
    val remainingActiveCount: Int,
    val isHabit: Boolean = false,
    val streakDays: Int = 0,
)

data class MotivationalWinCopy(
    val headline: String,
    val message: String,
    val allClear: Boolean,
)

fun buildMotivationalWinCopy(event: CelebrationEvent): MotivationalWinCopy {
    val cleanTitle = event.taskTitle.trim().let {
        if (it.length > 28) "${it.take(27).trimEnd()}…" else it
    }
    if (event.isHabit) {
        val streakText = if (event.streakDays > 0) "${event.streakDays}-day streak" else "today's win"
        val seed = kotlin.math.abs(event.eventId xor cleanTitle.hashCode().toLong())
        if (event.remainingActiveCount <= 0) {
            val headlines = listOf(
                "All Habits Crushed Today!",
                "Daily Sweep Complete!",
                "Unstoppable Momentum!",
            )
            return MotivationalWinCopy(
                headline = headlines[(seed % headlines.size).toInt()],
                message = "You finished \"$cleanTitle\" — $streakText locked in! See you tomorrow.",
                allClear = true,
            )
        }
        val headlines = listOf(
            if (event.streakDays >= 2) "Day ${event.streakDays} Streak — Yes!" else "Habit Locked In!",
            "Keep the Flame Alive!",
            "Showing Up Pays Off!",
            "Boom! Habit Complete!",
        )
        val encouragements = listOf(
            "\"$cleanTitle\" done for today • $streakText • ${event.remainingActiveCount} left.",
            "Way to stay consistent on \"$cleanTitle\" — $streakText! (${event.remainingActiveCount} left)",
            "Cheers to you! \"$cleanTitle\" checked off • ${event.remainingActiveCount} more today.",
        )
        return MotivationalWinCopy(
            headline = headlines[(seed % headlines.size).toInt()],
            message = encouragements[((seed / 3) % encouragements.size).toInt()],
            allClear = false,
        )
    }
    if (event.remainingActiveCount <= 0) {
        val headlines = listOf(
            "All Clear! Slate Conquered",
            "100% Complete — Big Win!",
            "Everything Checked Off!",
        )
        val idx = ((event.eventId xor cleanTitle.hashCode().toLong()).let { kotlin.math.abs(it) } % headlines.size).toInt()
        return MotivationalWinCopy(
            headline = headlines[idx],
            message = "You finished \"$cleanTitle\" — take a moment to enjoy the win.",
            allClear = true,
        )
    }

    val headlines = listOf(
        "Win Unlocked!",
        "Nice Work! Keep Rolling",
        "Done & Dusted!",
        "Momentum Building!",
        "Crushed That Task!",
    )
    val encouragements = listOf(
        "\"$cleanTitle\" is off your plate • ${event.remainingActiveCount} left to go.",
        "Checked off \"$cleanTitle\" — small wins stack fast! (${event.remainingActiveCount} left)",
        "\"$cleanTitle\" complete • ${event.remainingActiveCount} remaining on your slate.",
    )
    val seed = kotlin.math.abs(event.eventId xor cleanTitle.hashCode().toLong())
    return MotivationalWinCopy(
        headline = headlines[(seed % headlines.size).toInt()],
        message = encouragements[((seed / 3) % encouragements.size).toInt()],
        allClear = false,
    )
}

@Composable
fun CelebrationHostOverlay(
    event: CelebrationEvent?,
    theme: GlassThemePreset,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(event?.eventId) {
        if (event != null) {
            delay(2700L)
            onDismiss()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        val palette = MaterialTheme.glass
        val accent = theme.accentColor(palette.isLight)
        if (event != null) {
            val habitGreen = if (palette.isLight) Color(0xFF16A34A) else Color(0xFF4ADE80)
            ConfettiBurstCanvas(
                eventId = event.eventId,
                primaryAccent = if (event.isHabit) habitGreen else accent,
                secondaryAccent = when {
                    event.isHabit -> accent
                    event.tag != TaskTag.NONE -> event.tag.displayColor(palette.isLight)
                    else -> theme.borderColor(palette.isLight)
                },
                modifier = Modifier.fillMaxSize(),
            )
        }

        AnimatedVisibility(
            visible = event != null,
            enter = fadeIn(tween(220)) +
                slideInVertically(
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { -it / 2 },
                ) +
                scaleIn(
                    initialScale = 0.92f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                ),
            exit = fadeOut(tween(240)) + slideOutVertically(targetOffsetY = { -it / 2 }) + scaleOut(targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            event?.let { activeEvent ->
                AnimatedContent(
                    targetState = activeEvent,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "win_banner_swap",
                ) { shownEvent ->
                    MotivationalWinBanner(
                        event = shownEvent,
                        theme = theme,
                        onDismiss = onDismiss,
                    )
                }
            }
        }
    }
}

@Composable
fun MotivationalWinBanner(
    event: CelebrationEvent,
    theme: GlassThemePreset,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val copy = remember(event.eventId) { buildMotivationalWinCopy(event) }
    val themeAccent = theme.accentColor(palette.isLight)
    val habitGreen = if (palette.isLight) Color(0xFF16A34A) else Color(0xFF4ADE80)
    val highlightColor = when {
        event.isHabit -> habitGreen
        event.tag != TaskTag.NONE -> event.tag.displayColor(palette.isLight)
        else -> themeAccent
    }
    val cardShape = remember { RoundedCornerShape(20.dp) }

    Row(
        modifier = modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.bannerBackground)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        highlightColor.copy(alpha = if (palette.isLight) 0.14f else 0.2f),
                        themeAccent.copy(alpha = 0.08f),
                        Color.Transparent,
                    )
                )
            )
            .border(1.3.dp, highlightColor.copy(alpha = 0.65f), cardShape)
            .clickable(onClick = onDismiss)
            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
            .testTag("celebration_win_banner"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(highlightColor.copy(alpha = 0.18f))
                .border(1.dp, highlightColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(
                    when {
                        copy.allClear -> R.drawable.ic_ui_emoji_events
                        event.isHabit -> R.drawable.ic_ui_flame
                        else -> R.drawable.ic_ui_auto_awesome
                    }
                ),
                contentDescription = null,
                tint = highlightColor,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = copy.headline,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = copy.message,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(48.dp)
                .testTag("celebration_dismiss_button"),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ui_close),
                contentDescription = stringResource(R.string.cd_dismiss_celebration),
                tint = palette.textMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private data class ConfettiParticle(
    val originXFraction: Float,
    val originYFraction: Float,
    val velocityX: Float,
    val velocityY: Float,
    val gravity: Float,
    val initialRotation: Float,
    val rotationSpeed: Float,
    val wobbleFreq: Float,
    val wobblePhase: Float,
    val widthDp: Float,
    val heightDp: Float,
    val isCircle: Boolean,
    val color: Color,
)

@Composable
fun ConfettiBurstCanvas(
    eventId: Long,
    primaryAccent: Color,
    secondaryAccent: Color,
    modifier: Modifier = Modifier,
    originYFraction: Float = 0.24f,
) {
    val progress = remember(eventId) { Animatable(0f) }

    val particles = remember(eventId, primaryAccent, secondaryAccent) {
        val rng = Random(eventId)
        val palette = listOf(
            primaryAccent,
            secondaryAccent,
            Color(0xFFFACC15),
            Color(0xFF34D399),
            Color(0xFF38BDF8),
            Color(0xFFFB7185),
            Color(0xFFF8FAFC),
        )
        List(48) { idx ->
            val fromLeft = idx % 2 == 0
            val baseAngleDeg = if (fromLeft) -65f + rng.nextFloat() * 55f else -120f + rng.nextFloat() * 55f
            val angleRad = (baseAngleDeg * PI / 180.0).toFloat()
            val speed = 260f + rng.nextFloat() * 340f
            ConfettiParticle(
                originXFraction = if (fromLeft) 0.28f + rng.nextFloat() * 0.14f else 0.58f + rng.nextFloat() * 0.14f,
                originYFraction = originYFraction + (rng.nextFloat() - 0.5f) * 0.06f,
                velocityX = cos(angleRad) * speed,
                velocityY = sin(angleRad) * speed,
                gravity = 560f + rng.nextFloat() * 240f,
                initialRotation = rng.nextFloat() * 360f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 620f,
                wobbleFreq = 4f + rng.nextFloat() * 6f,
                wobblePhase = rng.nextFloat() * 6.28f,
                widthDp = 5.5f + rng.nextFloat() * 5.5f,
                heightDp = 3.5f + rng.nextFloat() * 4.5f,
                isCircle = idx % 4 == 0,
                color = palette[idx % palette.size],
            )
        }
    }

    LaunchedEffect(eventId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = LinearEasing),
        )
    }

    Canvas(modifier = modifier) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val tSeconds = p * 1.9f
        val alpha = when {
            p < 0.1f -> p / 0.1f
            p > 0.72f -> ((1f - p) / 0.28f).coerceIn(0f, 1f)
            else -> 1f
        }
        val densityScale = density

        particles.forEach { particle ->
            val drag = 1f - (p * 0.22f)
            val startX = size.width * particle.originXFraction
            val startY = size.height * particle.originYFraction
            val wobble = sin(tSeconds * particle.wobbleFreq + particle.wobblePhase) * 14f * densityScale
            val x = startX + (particle.velocityX * drag * tSeconds * densityScale * 0.45f) + wobble
            val y = startY + (particle.velocityY * tSeconds * densityScale * 0.48f) +
                (0.5f * particle.gravity * tSeconds * tSeconds * densityScale * 0.48f)

            if (y < -40f || y > size.height + 40f) return@forEach

            val angle = particle.initialRotation + particle.rotationSpeed * tSeconds
            val drawColor = particle.color.copy(alpha = alpha * 0.95f)
            val w = particle.widthDp * densityScale
            val h = particle.heightDp * densityScale

            if (particle.isCircle) {
                drawCircle(
                    color = drawColor,
                    radius = w * 0.48f,
                    center = Offset(x, y),
                )
            } else {
                rotate(degrees = angle, pivot = Offset(x, y)) {
                    drawRect(
                        color = drawColor,
                        topLeft = Offset(x - w / 2f, y - h / 2f),
                        size = Size(w, h),
                    )
                }
            }
        }
    }
}

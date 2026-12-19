package com.example.widget

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout as AndroidLayout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.TypedValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.width
import androidx.glance.layout.wrapContentHeight
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.R
import com.example.model.StrikeoutStyle

@Composable
internal fun WidgetTaskTitleText(
    title: String,
    isCompleted: Boolean,
    strikeoutStyle: StrikeoutStyle,
    textColor: ColorProvider,
    accentProvider: ColorProvider,
    fontSize: TextUnit,
    maxWidthDp: Dp,
) {
    if (!isCompleted || strikeoutStyle == StrikeoutStyle.REGULAR) {
        Text(
            text = title,
            style = TextStyle(
                color = textColor,
                fontSize = fontSize,
                fontWeight = if (isCompleted) FontWeight.Normal else FontWeight.Medium,
                textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            ),
            maxLines = 5,
        )
    } else {
        val context = LocalContext.current
        val lineMetrics = measureTextLinesDp(
            context = context,
            text = title,
            fontSizeSp = fontSize.value,
            maxWidthDp = maxWidthDp.value,
        )
        val strikeRes = if (strikeoutStyle == StrikeoutStyle.SQUIGGLY) {
            R.drawable.ic_strike_squiggly
        } else {
            R.drawable.ic_strike_zigzag
        }

        Box(
            modifier = GlanceModifier.fillMaxWidth(),
            contentAlignment = Alignment.TopStart,
        ) {
            Text(
                text = title,
                style = TextStyle(
                    color = textColor,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Normal,
                ),
                maxLines = 5,
            )
            Column(
                modifier = GlanceModifier.wrapContentHeight(),
            ) {
                lineMetrics.widthsDp.forEach { lineWidthDp ->
                    Box(
                        modifier = GlanceModifier
                            .width(lineWidthDp.dp)
                            .height(lineMetrics.lineHeightDp.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Image(
                            provider = ImageProvider(strikeRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            colorFilter = ColorFilter.tint(accentProvider),
                            modifier = GlanceModifier
                                .width(lineWidthDp.dp)
                                .height(10.dp),
                        )
                    }
                }
            }
        }
    }
}

private data class MeasuredLinesDp(
    val widthsDp: List<Float>,
    val lineHeightDp: Float,
)

private fun measureTextLinesDp(
    context: Context,
    text: String,
    fontSizeSp: Float,
    maxWidthDp: Float,
): MeasuredLinesDp {
    val safeMaxWidth = maxWidthDp.coerceAtLeast(24f)
    if (text.isEmpty()) {
        return MeasuredLinesDp(widthsDp = listOf(safeMaxWidth), lineHeightDp = 16f)
    }
    return runCatching {
        val metrics = context.resources.displayMetrics
        val density = metrics.density.coerceAtLeast(1f)
        val fontPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, fontSizeSp, metrics)
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontPx
            typeface = Typeface.DEFAULT
        }
        val maxPx = (safeMaxWidth * density).toInt().coerceAtLeast(1)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxPx)
            .setAlignment(AndroidLayout.Alignment.ALIGN_NORMAL)
            .setMaxLines(5)
            .build()

        val widths = (0 until layout.lineCount).map { line ->
            ((layout.getLineWidth(line) / density) + 1f).coerceIn(6f, safeMaxWidth)
        }
        val singleLineHeightDp = if (layout.lineCount > 0) {
            ((layout.getLineBottom(0) - layout.getLineTop(0)) / density).coerceAtLeast(14f)
        } else {
            16f
        }
        MeasuredLinesDp(
            widthsDp = widths.ifEmpty { listOf(safeMaxWidth) },
            lineHeightDp = singleLineHeightDp,
        )
    }.getOrElse {
        MeasuredLinesDp(widthsDp = listOf(safeMaxWidth), lineHeightDp = 16f)
    }
}

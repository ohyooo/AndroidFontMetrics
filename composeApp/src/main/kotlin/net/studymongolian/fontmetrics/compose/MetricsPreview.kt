package net.studymongolian.fontmetrics.compose

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LayoutColor = Color(0xFF616161)
private val LineColor = Color(0xFF236ECA)
private val BaselineColor = Color(0xFFB52D33)
private val InkColor = Color(0xFF007F70)

@Composable
internal fun MetricsPreview(text: String, style: TextStyle) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val insetPx = with(density) { 12.dp.roundToPx() }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val usableWidth = (with(density) { maxWidth.roundToPx() } - 2 * insetPx).coerceAtLeast(1)
        val result = remember(measurer, text, style, usableWidth) {
            measurer.measure(
                text = text,
                style = style,
                overflow = TextOverflow.Clip,
                maxLines = 4,
                constraints = Constraints(maxWidth = usableWidth)
            )
        }
        val ink = remember(result, insetPx, density, direction) {
            rasterInkBounds(result, insetPx, density, direction)
        }
        val previewHeight = with(density) { (result.size.height + 2 * insetPx).toDp() }
        val origin = Offset(insetPx.toFloat(), insetPx.toFloat())
        val shape = RoundedCornerShape(8.dp)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(previewHeight)
                    .clip(shape)
                    .background(Color.White)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            ) {
                val textWidth = result.size.width.toFloat()
                val textHeight = result.size.height.toFloat()
                val guideWidth = 1.dp.toPx()
                val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))

                for (line in 0 until result.lineCount) {
                    val top = origin.y + result.getLineTop(line)
                    val bottom = origin.y + result.getLineBottom(line)
                    val baseline = origin.y + result.getLineBaseline(line)
                    drawLine(
                        LineColor, Offset(origin.x, top), Offset(size.width - origin.x, top),
                        strokeWidth = guideWidth, pathEffect = dash
                    )
                    drawLine(
                        LineColor, Offset(origin.x, bottom), Offset(size.width - origin.x, bottom),
                        strokeWidth = guideWidth, pathEffect = dash
                    )
                    drawLine(
                        BaselineColor, Offset(origin.x, baseline), Offset(size.width - origin.x, baseline),
                        strokeWidth = guideWidth
                    )
                }
                drawRect(LayoutColor, origin, Size(textWidth, textHeight), style = Stroke(guideWidth))
                drawText(result, color = Color.Black, topLeft = origin)

                if (ink is InkSample.Painted) {
                    val bounds = ink.bounds
                    drawRect(
                        InkColor,
                        topLeft = origin + Offset(bounds.left.toFloat(), bounds.top.toFloat()),
                        size = Size(bounds.width.toFloat(), bounds.height.toFloat()),
                        style = Stroke(guideWidth)
                    )
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    LegendItem(LayoutColor, stringResource(R.string.legend_layout))
                    LegendItem(LineColor, stringResource(R.string.legend_lines))
                }
                Column(Modifier.weight(1f)) {
                    LegendItem(BaselineColor, stringResource(R.string.legend_baselines))
                    LegendItem(InkColor, stringResource(R.string.legend_ink))
                }
            }

            val typography = MaterialTheme.typography.bodySmall
            Text(
                stringResource(R.string.layout_value, result.size.width, result.size.height),
                style = typography
            )
            Text(
                when (ink) {
                    is InkSample.Painted -> stringResource(
                        R.string.ink_value, ink.bounds.width, ink.bounds.height
                    )
                    InkSample.Empty -> stringResource(R.string.ink_empty)
                    InkSample.TooLarge -> stringResource(R.string.ink_too_large)
                },
                style = typography
            )
            for (line in 0 until result.lineCount) {
                Text(
                    stringResource(
                        R.string.line_value,
                        line + 1,
                        result.getLineBottom(line) - result.getLineTop(line),
                        result.getLineBaseline(line)
                    ),
                    style = typography
                )
            }
            if (result.hasVisualOverflow) {
                Text(stringResource(R.string.truncation_note), style = typography)
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.width(14.dp).height(16.dp)) {
            drawLine(color, Offset(0f, center.y), Offset(size.width, center.y), strokeWidth = 2.dp.toPx())
        }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

private sealed interface InkSample {
    data class Painted(val bounds: IntRect) : InkSample
    data object Empty : InkSample
    data object TooLarge : InkSample
}

/**
 * Rasterize the same shaped layout without guides, then measure the nontransparent pixels.
 * Padding lets the sample capture ordinary overhangs outside the layout box.
 */
private fun rasterInkBounds(
    result: TextLayoutResult,
    inset: Int,
    density: Density,
    direction: LayoutDirection
): InkSample {
    val width = (result.size.width + 2 * inset).coerceAtLeast(1)
    val height = (result.size.height + 2 * inset).coerceAtLeast(1)
    if (width.toLong() * height > 2_000_000L) return InkSample.TooLarge

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    try {
        CanvasDrawScope().draw(
            density = density,
            layoutDirection = direction,
            canvas = ComposeCanvas(AndroidCanvas(bitmap)),
            size = Size(width.toFloat(), height.toFloat())
        ) {
            drawText(result, color = Color.Black, topLeft = Offset(inset.toFloat(), inset.toFloat()))
        }

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        var left = width
        var top = height
        var right = -1
        var bottom = -1
        for (y in 0 until height) {
            val start = y * width
            for (x in 0 until width) {
                if (pixels[start + x] ushr 24 == 0) continue
                if (x < left) left = x
                if (x > right) right = x
                if (y < top) top = y
                if (y > bottom) bottom = y
            }
        }
        return if (right == -1) {
            InkSample.Empty
        } else {
            InkSample.Painted(IntRect(left - inset, top - inset, right + 1 - inset, bottom + 1 - inset))
        }
    } finally {
        bitmap.recycle()
    }
}

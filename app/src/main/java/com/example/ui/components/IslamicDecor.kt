package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.UrduFontFamily
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun formatCount(value: Long): String {
    return NumberFormat.getIntegerInstance(Locale.US).format(value)
}

/**
 * Renders authentic Arabic recitation text using bundled Amiri serif font with RTL direction.
 */
@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontSize: TextUnit = 24.sp,
    lineHeight: TextUnit = (fontSize.value * 1.65f).sp,
    textAlign: TextAlign = TextAlign.Center,
    fontWeight: FontWeight = FontWeight.Normal,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = maxLines,
        style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = AmiriFontFamily,
            fontSize = fontSize,
            lineHeight = lineHeight,
            fontWeight = fontWeight,
            textAlign = textAlign,
            textDirection = TextDirection.Rtl
        )
    )
}

/**
 * Renders readable Urdu meaning / transliteration using bundled Noto Nastaliq Urdu font
 * with generous line height so Nastaliq ascenders and descenders never clip.
 */
@Composable
fun UrduText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    fontSize: TextUnit = 14.sp,
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = maxLines,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = UrduFontFamily,
            fontSize = fontSize,
            lineHeight = (fontSize.value * 2.15f).sp,
            textAlign = textAlign,
            textDirection = TextDirection.Rtl
        )
    )
}

/**
 * Subtle decorative eight-point Islamic Rub el Hizb star emblem drawn cleanly on Canvas.
 */
@Composable
fun RubElHizbIcon(
    modifier: Modifier = Modifier,
    tint: Color = GoldAntique,
    strokeWidth: Float = 2f
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val side = size.minDimension * 0.62f
        val half = side / 2f

        val rectPath = Path().apply {
            moveTo(center.x - half, center.y - half)
            lineTo(center.x + half, center.y - half)
            lineTo(center.x + half, center.y + half)
            lineTo(center.x - half, center.y + half)
            close()
        }

        drawPath(rectPath, color = tint, style = Stroke(width = strokeWidth))
        rotate(degrees = 45f, pivot = center) {
            drawPath(rectPath, color = tint, style = Stroke(width = strokeWidth))
        }
        drawCircle(
            color = tint.copy(alpha = 0.8f),
            radius = side * 0.16f,
            center = center
        )
    }
}

/**
 * Subtle ornamental Islamic divider line with centered geometric star.
 */
@Composable
fun IslamicDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = color, thickness = 0.75.dp)
        Spacer(modifier = Modifier.width(10.dp))
        RubElHizbIcon(modifier = Modifier.size(16.dp), tint = color, strokeWidth = 1.6f)
        Spacer(modifier = Modifier.width(10.dp))
        HorizontalDivider(modifier = Modifier.weight(1f), color = color, thickness = 0.75.dp)
    }
}

/**
 * Delicate repeating Islamic geometric lattice background drawn directly on Canvas,
 * adapting seamlessly to both light cream and deep midnight emerald themes.
 */
@Composable
fun IslamicPatternBackdrop(
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.06f)
) {
    Canvas(modifier = modifier) {
        val step = 64.dp.toPx()
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        val radius = step * 0.44f

        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * step + if (r % 2 == 0) 0f else step / 2f
                val cy = r * step
                val center = Offset(cx, cy)

                // Draw subtle 8-point rosette star
                val path = Path()
                for (i in 0 until 8) {
                    val outerAngle = (i * 45.0) * PI / 180.0
                    val innerAngle = (i * 45.0 + 22.5) * PI / 180.0
                    val ox = cx + (radius * cos(outerAngle)).toFloat()
                    val oy = cy + (radius * sin(outerAngle)).toFloat()
                    val ix = cx + (radius * 0.56f * cos(innerAngle)).toFloat()
                    val iy = cy + (radius * 0.56f * sin(innerAngle)).toFloat()
                    if (i == 0) path.moveTo(ox, oy) else path.lineTo(ox, oy)
                    path.lineTo(ix, iy)
                }
                path.close()
                drawPath(path, color = lineColor, style = Stroke(width = 1.2f))
                drawCircle(
                    color = lineColor,
                    radius = radius * 0.2f,
                    center = center,
                    style = Stroke(width = 0.9f)
                )
            }
        }
    }
}

/**
 * Circular animated progress gauge rendered on Canvas with golden arc and subtle bead ticks.
 */
@Composable
fun CircularTasbeehArc(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColor: Color = MaterialTheme.colorScheme.secondary,
    strokeWidth: Float = 22f,
    showBeadTicks: Boolean = true,
    content: @Composable () -> Unit = {}
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val inset = strokeWidth / 2f + 12.dp.toPx()
            val arcSize = androidx.compose.ui.geometry.Size(
                width = (size.width - inset * 2).coerceAtLeast(1f),
                height = (size.height - inset * 2).coerceAtLeast(1f)
            )
            val topLeft = Offset(inset, inset)
            val center = Offset(size.width / 2f, size.height / 2f)

            if (showBeadTicks) {
                val tickRadius = size.minDimension / 2f - 4.dp.toPx()
                val beadCount = 33
                for (i in 0 until beadCount) {
                    val angle = (-90.0 + i * (360.0 / beadCount)) * PI / 180.0
                    val bx = center.x + (tickRadius * cos(angle)).toFloat()
                    val by = center.y + (tickRadius * sin(angle)).toFloat()
                    val isMajor = i % 11 == 0
                    val lit = i < (clamped * beadCount).toInt()
                    drawCircle(
                        color = when {
                            lit -> progressColor
                            isMajor -> progressColor.copy(alpha = 0.45f)
                            else -> trackColor.copy(alpha = 0.85f)
                        },
                        radius = if (isMajor) 4.dp.toPx() else 2.4.dp.toPx(),
                        center = Offset(bx, by)
                    )
                }
            }

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            if (clamped > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * clamped,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

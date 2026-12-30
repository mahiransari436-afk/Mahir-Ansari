package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalIslamicAccents
import kotlin.math.cos
import kotlin.math.sin

/**
 * Classic 8-pointed Islamic geometric star badge for Surah & Ayah numbering.
 */
@Composable
fun IslamicStarBadge(
    numberText: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    strokeColor: Color = LocalIslamicAccents.current.gold,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val side = this.size.minDimension * 0.68f
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val half = side / 2f

            drawRect(
                color = strokeColor,
                topLeft = Offset(cx - half, cy - half),
                size = Size(side, side),
                style = Stroke(width = 1.6.dp.toPx()),
            )
            rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                drawRect(
                    color = strokeColor,
                    topLeft = Offset(cx - half, cy - half),
                    size = Size(side, side),
                    style = Stroke(width = 1.6.dp.toPx()),
                )
            }
        }
        Text(
            text = numberText,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = textColor,
        )
    }
}

/**
 * Subtle decorative repeating 8-point geometric lattice overlay for premium Islamic cards.
 */
@Composable
fun IslamicPatternOverlay(
    modifier: Modifier = Modifier,
    color: Color = LocalIslamicAccents.current.ornamentTint,
) {
    Canvas(modifier = modifier) {
        val step = 44.dp.toPx()
        val r = step * 0.34f
        var y = step / 2f
        while (y < size.height + step) {
            var x = step / 2f
            while (x < size.width + step) {
                val path = Path()
                for (i in 0 until 8) {
                    val angle = Math.toRadians((i * 45).toDouble())
                    val px = x + r * cos(angle).toFloat()
                    val py = y + r * sin(angle).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = color, style = Stroke(width = 1.dp.toPx()))
                x += step
            }
            y += step
        }
    }
}

/**
 * Ornamental gold hairline divider with central diamond emblem.
 */
@Composable
fun GoldOrnamentDivider(
    modifier: Modifier = Modifier,
    color: Color = LocalIslamicAccents.current.gold.copy(alpha = 0.55f),
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color.copy(alpha = 0.35f)),
        )
        Spacer(Modifier.width(10.dp))
        Canvas(modifier = Modifier.size(10.dp)) {
            val c = size.minDimension / 2f
            val path = Path().apply {
                moveTo(c, 0f)
                lineTo(size.width, c)
                lineTo(c, size.height)
                lineTo(0f, c)
                close()
            }
            drawPath(path, color = color)
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color.copy(alpha = 0.35f)),
        )
    }
}

/**
 * Astronomical moon phase visualizer rendered using Canvas.
 */
@Composable
fun MoonPhaseGraphic(
    illuminationFraction: Double,
    isWaxing: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
) {
    val accents = LocalIslamicAccents.current
    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f - 4.dp.toPx()
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f

        // Dark lunar sphere base
        drawCircle(
            color = Color(0xFF0E2B22),
            radius = radius,
            center = Offset(cx, cy),
        )

        // Illuminated golden face
        val startAngle = if (isWaxing) -90f else 90f
        drawArc(
            color = accents.goldBright,
            startAngle = startAngle,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - radius, cy - radius),
            size = Size(radius * 2f, radius * 2f),
        )

        // Terminator ellipse
        val factor = (1.0 - 2.0 * illuminationFraction).toFloat() // 1 at new, 0 at quarter, -1 at full
        val rx = kotlin.math.abs(factor) * radius
        if (rx > 0.5f) {
            val fillColor = if (factor > 0f) Color(0xFF0E2B22) else accents.goldBright
            drawOval(
                color = fillColor,
                topLeft = Offset(cx - rx, cy - radius),
                size = Size(rx * 2f, radius * 2f),
            )
        }

        // Delicate outer rim
        drawCircle(
            color = accents.gold.copy(alpha = 0.5f),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.4.dp.toPx()),
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    val accents = LocalIslamicAccents.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(accents.goldContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accents.onGoldContainer,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

package com.example.habittracker.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.ui.theme.tint
import java.time.LocalDate

/** Шеңбердің бір бөлігі = бір әдет. progress: 0 бос, 1 толық боялған. */
data class RingSegment(val id: Long, val color: Color, val progress: Float)

/** Күн шеңбері. Бөлік саны әдет санына тең, белгі қойылғанда бөлік сызылып шығады. */
@Composable
fun DayRing(
    segments: List<RingSegment>,
    strokeWidth: Dp,
    modifier: Modifier = Modifier,
    animated: Boolean = false,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    val shown = if (animated) {
        segments.map { segment ->
            key(segment.id) {
                val progress by animateFloatAsState(
                    targetValue = segment.progress,
                    animationSpec = tween(durationMillis = 450),
                    label = "segment"
                )
                segment.copy(progress = progress)
            }
        }
    } else {
        segments
    }
    Canvas(modifier) { drawRing(shown, strokeWidth.toPx(), trackColor) }
}

/** Сол күні бар әдеттерден шеңбер бөліктерін жасайды. Өлшенетін әдет жартылай боялуы мүмкін. */
@Composable
fun ringSegments(habits: List<TrackedHabit>, date: LocalDate): List<RingSegment> =
    habits.filter { it.isActiveOn(date) }.map { habit ->
        RingSegment(habit.id, habit.color.tint(), habit.logOn(date).progress)
    }

private fun DrawScope.drawRing(segments: List<RingSegment>, stroke: Float, trackColor: Color) {
    val diameter = size.minDimension - stroke
    if (diameter <= 0f) return
    val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)

    fun arc(color: Color, start: Float, sweep: Float, cap: StrokeCap) = drawArc(
        color = color,
        startAngle = start,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = topLeft,
        size = Size(diameter, diameter),
        style = Stroke(stroke, cap = cap)
    )

    if (segments.size <= 1) {
        arc(trackColor, TOP, 360f, StrokeCap.Butt)
        segments.firstOrNull()?.takeIf { it.progress > 0f }?.let {
            arc(it.color, TOP, 360f * it.progress, StrokeCap.Round)
        }
        return
    }

    val step = 360f / segments.size
    // Дөңгелек ұш доғаны екі жағынан ұзартады, оны алдын ала шегереміз.
    val capAngle = Math.toDegrees((stroke / diameter).toDouble()).toFloat()
    val isRound = step > 2 * capAngle + 2 * GAP
    val cap = if (isRound) StrokeCap.Round else StrokeCap.Butt
    val inset = if (isRound) capAngle + GAP / 2 else step * 0.1f
    val sweep = step - 2 * inset

    segments.forEachIndexed { index, segment ->
        val start = TOP + index * step + inset
        arc(trackColor, start, sweep, cap)
        if (segment.progress > 0f) arc(segment.color, start, sweep * segment.progress, cap)
    }
}

private const val TOP = -90f
private const val GAP = 7f

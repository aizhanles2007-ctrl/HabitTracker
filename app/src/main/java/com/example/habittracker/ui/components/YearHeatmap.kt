package com.example.habittracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import java.time.LocalDate

private val CELL = 13.dp
private val GAP = 3.dp

/**
 * Бір жылдың картасы: баған = апта, қатар = апта күні, түс қанықтығы = орындалған үлес.
 * 365 бөлек элемент баяу болар еді, сондықтан бәрі бір Canvas-та салынады.
 */
@Composable
fun YearHeatmap(
    year: Int,
    today: LocalDate,
    color: Color,
    description: String,
    modifier: Modifier = Modifier,
    progress: (LocalDate) -> Float
) {
    val first = LocalDate.of(year, 1, 1)
    val offset = first.dayOfWeek.value - 1
    val weeks = (offset + first.lengthOfYear() + 6) / 7
    val track = MaterialTheme.colorScheme.surfaceVariant
    val months = stringArrayResource(R.array.months_short)
    val scroll = rememberScrollState()

    // Алдымен бүгінгі апта көрінеді, бұрынғы айларға сырғытып жетеді.
    val cellStep = with(LocalDensity.current) { (CELL + GAP).toPx() }
    val shownWeek = if (year == today.year) (offset + today.dayOfYear - 1) / 7 else 0
    LaunchedEffect(year, scroll.maxValue, scroll.viewportSize) {
        scroll.scrollTo(((shownWeek + 2) * cellStep - scroll.viewportSize).toInt())
    }

    Column(
        modifier
            .semantics { contentDescription = description }
            .horizontalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Canvas(Modifier.width((CELL + GAP) * weeks).height((CELL + GAP) * 7)) {
            val cell = CELL.toPx()
            val step = (CELL + GAP).toPx()
            for (index in 0 until first.lengthOfYear()) {
                val day = first.plusDays(index.toLong())
                val value = if (day > today) 0f else progress(day)
                val alpha = if (day > today) 0.45f else 1f
                drawRoundRect(
                    color = (if (value == 0f) track else lerp(track, color, 0.3f + 0.7f * value))
                        .copy(alpha = alpha),
                    topLeft = Offset((index + offset) / 7 * step, (index + offset) % 7 * step),
                    size = Size(cell, cell),
                    cornerRadius = CornerRadius(cell * 0.32f)
                )
            }
        }
        // Ай атаулары өз бірінші аптасының астында тұрады.
        Row(Modifier.clearAndSetSemantics { }) {
            val starts = (1..12).map { (offset + LocalDate.of(year, it, 1).dayOfYear - 1) / 7 }
            months.forEachIndexed { index, name ->
                val end = starts.getOrElse(index + 1) { weeks }
                Text(
                    name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.width((CELL + GAP) * (end - starts[index]))
                )
            }
        }
    }
}

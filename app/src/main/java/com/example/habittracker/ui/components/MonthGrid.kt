package com.example.habittracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import java.time.LocalDate
import java.time.YearMonth

/** Дүйсенбіден басталатын ай торы. Әр күннің көрінісін экранның өзі береді. */
@Composable
fun MonthGrid(
    month: YearMonth,
    modifier: Modifier = Modifier,
    day: @Composable (LocalDate) -> Unit
) {
    val emptyCells = month.atDay(1).dayOfWeek.value - 1
    val cells = List<LocalDate?>(emptyCells) { null } +
        (1..month.lengthOfMonth()).map(month::atDay)

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        WeekdayLabels()
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { index ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        week.getOrNull(index)?.let { day(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekdayLabels() {
    // Экран оқу құралы күннің толық атын оқиды, қысқартулар тек көзге арналған.
    Row(Modifier.fillMaxWidth().clearAndSetSemantics { }) {
        stringArrayResource(R.array.weekdays_short).forEach { name ->
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

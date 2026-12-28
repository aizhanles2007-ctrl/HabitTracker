package com.example.habittracker.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.ui.components.CenteredContent
import com.example.habittracker.ui.components.CircleButton
import com.example.habittracker.ui.components.DayRing
import com.example.habittracker.ui.components.HabitIconTile
import com.example.habittracker.ui.components.LoadingContent
import com.example.habittracker.ui.components.MonthGrid
import com.example.habittracker.ui.components.ScreenTitle
import com.example.habittracker.ui.components.SectionCard
import com.example.habittracker.ui.components.amountText
import com.example.habittracker.ui.components.dayAndMonth
import com.example.habittracker.ui.components.monthTitle
import com.example.habittracker.ui.components.ringSegments
import com.example.habittracker.ui.components.weekdayName
import com.example.habittracker.ui.theme.fill
import java.time.LocalDate

@Composable
fun CalendarScreen(viewModel: CalendarViewModel = viewModel(factory = CalendarViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarContent(
        state = state,
        onSelectDate = viewModel::selectDate,
        onPreviousMonth = viewModel::showPreviousMonth,
        onNextMonth = viewModel::showNextMonth
    )
}

@Composable
fun CalendarContent(
    state: CalendarUiState,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    if (state.isLoading) {
        LoadingContent()
        return
    }

    CenteredContent {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScreenTitle(monthTitle(state.month, state.today), Modifier.weight(1f))
                CircleButton(
                    icon = R.drawable.ic_back,
                    description = stringResource(R.string.previous),
                    onClick = onPreviousMonth,
                    enabled = state.canGoBack
                )
                CircleButton(
                    icon = R.drawable.ic_next,
                    description = stringResource(R.string.next),
                    onClick = onNextMonth,
                    enabled = state.canGoForward
                )
            }
            SectionCard(contentPadding = PaddingValues(horizontal = 4.dp, vertical = 16.dp)) {
                MonthGrid(state.month) { day ->
                    CalendarDay(
                        day = day,
                        state = state,
                        onClick = { onSelectDate(day) }
                    )
                }
            }
            SelectedDay(state)
        }
    }
}

@Composable
private fun CalendarDay(day: LocalDate, state: CalendarUiState, onClick: () -> Unit) {
    val isFuture = day > state.today
    val isSelected = day == state.selectedDate
    val segments = ringSegments(state.habits, day)
    val description = if (segments.isEmpty() || isFuture) {
        dayAndMonth(day)
    } else {
        stringResource(
            R.string.chart_day,
            dayAndMonth(day),
            segments.count { it.progress > 0f },
            segments.size
        )
    }
    // Екі таңбалы сан шағын шеңберге сыюы үшін қаріп өлшемі бекітілген.
    val fontSize = with(LocalDensity.current) { 14.dp.toSp() }

    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(
                if (isSelected) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent
            )
            .selectable(selected = isSelected, enabled = !isFuture, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        if (!isFuture && segments.isNotEmpty()) {
            DayRing(segments, strokeWidth = 4.5.dp, modifier = Modifier.size(42.dp))
        }
        Text(
            "${day.dayOfMonth}",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = fontSize),
            fontWeight = if (day == state.today) FontWeight.Bold else FontWeight.Medium,
            color = if (isFuture) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.clearAndSetSemantics { }
        )
    }
}

@Composable
private fun SelectedDay(state: CalendarUiState) {
    val date = state.selectedDate
    val habits = state.selectedHabits
    val done = habits.count { it.isDoneOn(date) }
    SectionCard(spacing = 14.dp) {
        Column {
            Text(
                "${dayAndMonth(date)}, ${weekdayName(date)}",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                when {
                    habits.isEmpty() -> stringResource(R.string.calendar_no_habits)
                    done == habits.size -> stringResource(R.string.full_day)
                    else -> stringResource(R.string.home_progress, done, habits.size)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        habits.forEach { DayHabit(it, date) }
    }
}

@Composable
private fun DayHabit(habit: TrackedHabit, date: LocalDate) {
    val log = habit.logOn(date)
    val isDone = log.isDone
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HabitIconTile(
            icon = habit.icon,
            containerColor = if (isDone) habit.color.fill() else colors.surfaceVariant,
            size = 38.dp
        )
        Column(Modifier.weight(1f)) {
            Text(habit.name, style = MaterialTheme.typography.bodyLarge)
            if (log.note.isNotEmpty()) {
                Text(
                    "📝 ${log.note}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
        Text(
            if (habit.isSimple) {
                stringResource(if (isDone) R.string.done else R.string.not_done)
            } else {
                LocalContext.current.amountText(log, habit.unit)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )
    }
}

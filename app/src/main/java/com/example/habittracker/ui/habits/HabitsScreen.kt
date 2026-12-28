package com.example.habittracker.ui.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.ui.components.CenteredContent
import com.example.habittracker.ui.components.CircleButton
import com.example.habittracker.ui.components.EmptyHabits
import com.example.habittracker.ui.components.HabitCard
import com.example.habittracker.ui.components.LoadingContent
import com.example.habittracker.ui.components.ScreenTitle
import com.example.habittracker.ui.components.withUnit
import com.example.habittracker.ui.theme.tint
import java.time.LocalDate

@Composable
fun HabitsScreen(
    onAddHabit: () -> Unit,
    onOpenHabit: (Long) -> Unit,
    viewModel: HabitsViewModel = viewModel(factory = HabitsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HabitsContent(state, onAddHabit, onOpenHabit)
}

@Composable
fun HabitsContent(state: HabitsUiState, onAddHabit: () -> Unit, onOpenHabit: (Long) -> Unit) {
    if (state.isLoading) {
        LoadingContent()
        return
    }

    CenteredContent {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "header") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ScreenTitle(stringResource(R.string.habits_title), Modifier.weight(1f))
                    CircleButton(
                        icon = R.drawable.ic_add,
                        description = stringResource(R.string.add_habit),
                        onClick = onAddHabit,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            if (state.habits.isEmpty()) {
                item(key = "empty") { EmptyHabits(onAddHabit) }
            } else {
                item(key = "caption") { ListCaption(state.habits.size) }
                items(state.habits, key = { it.id }) { habit ->
                    HabitCard(
                        name = habit.name,
                        subtitle = habitSubtitle(habit),
                        color = habit.color,
                        icon = habit.icon,
                        onClick = { onOpenHabit(habit.id) },
                        modifier = Modifier.animateItem()
                    ) {
                        WeekDots(habit, state.week)
                    }
                }
            }
        }
    }
}

/** «2000 мл · ⏰ 09:00» немесе сипаттамасы. */
@Composable
private fun habitSubtitle(habit: TrackedHabit): String = listOfNotNull(
    if (habit.isSimple) null else LocalContext.current.withUnit(habit.goal, habit.unit),
    habit.reminderTime?.let { "⏰ $it" }
).joinToString("  ").ifEmpty { habit.description }

@Composable
private fun ListCaption(count: Int) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.padding(top = 12.dp, bottom = 4.dp)) {
        Text(
            stringResource(R.string.habits_count, count),
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            modifier = Modifier.weight(1f)
        )
        Text(
            stringResource(R.string.this_week),
            style = MaterialTheme.typography.bodyMedium,
            color = color
        )
    }
}

/** Дүйсенбіден жексенбіге дейінгі жеті нүкте. */
@Composable
private fun WeekDots(habit: TrackedHabit, week: List<LocalDate>) {
    val tint = habit.color.tint()
    val empty = MaterialTheme.colorScheme.surfaceVariant
    val description = stringResource(R.string.week_marks, week.count(habit::isDoneOn))
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .padding(end = 10.dp)
            .clearAndSetSemantics { contentDescription = description }
    ) {
        week.forEach { day ->
            Box(
                Modifier
                    .size(10.dp)
                    .background(if (habit.isDoneOn(day)) tint else empty, CircleShape)
            )
        }
    }
}

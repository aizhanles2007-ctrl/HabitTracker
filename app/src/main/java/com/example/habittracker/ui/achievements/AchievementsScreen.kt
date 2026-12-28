package com.example.habittracker.ui.achievements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.domain.earnedMilestones
import com.example.habittracker.domain.nextMilestone
import com.example.habittracker.ui.components.BackHeader
import com.example.habittracker.ui.components.CenteredContent
import com.example.habittracker.ui.components.HabitIconTile
import com.example.habittracker.ui.components.LoadingContent
import com.example.habittracker.ui.components.MilestoneRow
import com.example.habittracker.ui.components.SectionCard
import com.example.habittracker.ui.habits.HabitsUiState
import com.example.habittracker.ui.habits.HabitsViewModel
import com.example.habittracker.ui.theme.fill
import java.time.LocalDate

/** Әр әдеттің үш белгісі. Дерегі әдеттер тізімімен бірдей, сондықтан ViewModel ортақ. */
@Composable
fun AchievementsScreen(
    onBack: () -> Unit,
    viewModel: HabitsViewModel = viewModel(factory = HabitsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AchievementsContent(state, onBack)
}

@Composable
fun AchievementsContent(state: HabitsUiState, onBack: () -> Unit) {
    if (state.isLoading) {
        LoadingContent()
        return
    }
    CenteredContent(Modifier.systemBarsPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackHeader(stringResource(R.string.achievements), onBack)
                    Text(
                        stringResource(R.string.achievements_text),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(state.habits, key = { it.id }) { HabitAchievements(it, state.today) }
        }
    }
}

@Composable
private fun HabitAchievements(habit: TrackedHabit, today: LocalDate) {
    SectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HabitIconTile(habit.icon, containerColor = habit.color.fill())
            Column(Modifier.weight(1f)) {
                Text(habit.name, style = MaterialTheme.typography.titleMedium)
                val next = nextMilestone(habit, today)
                Text(
                    if (next == null) {
                        stringResource(R.string.all_badges)
                    } else {
                        stringResource(R.string.next_badge, next.first.days, next.second)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        MilestoneRow(earnedMilestones(habit), habit.color.fill())
    }
}

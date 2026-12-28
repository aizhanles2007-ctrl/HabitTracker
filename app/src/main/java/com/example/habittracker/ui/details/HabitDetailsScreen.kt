package com.example.habittracker.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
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
import com.example.habittracker.ui.components.DaySheet
import com.example.habittracker.ui.components.FigureCard
import com.example.habittracker.ui.components.HabitIconTile
import com.example.habittracker.ui.components.LoadingContent
import com.example.habittracker.ui.components.MilestoneDialog
import com.example.habittracker.ui.components.MilestoneRow
import com.example.habittracker.ui.components.MonthGrid
import com.example.habittracker.ui.components.PeriodHeader
import com.example.habittracker.ui.components.PrimaryButton
import com.example.habittracker.ui.components.RingSegment
import com.example.habittracker.ui.components.SectionCard
import com.example.habittracker.ui.components.YearHeatmap
import com.example.habittracker.ui.components.amountText
import com.example.habittracker.ui.components.dayAndMonth
import com.example.habittracker.ui.components.monthTitle
import com.example.habittracker.ui.components.withUnit
import com.example.habittracker.ui.theme.fill
import com.example.habittracker.ui.theme.tint
import java.time.LocalDate

@Composable
fun HabitDetailsScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: HabitDetailsViewModel = viewModel(factory = HabitDetailsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isDeleted = !state.isLoading && state.habit == null
    LaunchedEffect(isDeleted) { if (isDeleted) onBack() }
    // Ашылған күн мәтін түрінде сақталады: экран бұрылса да терезе жабылмайды.
    var openedDay by rememberSaveable { mutableStateOf<String?>(null) }

    HabitDetailsContent(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onSelectHabit = viewModel::selectHabit,
        onOpenDay = { openedDay = it.toString() },
        onPreviousMonth = viewModel::showPreviousMonth,
        onNextMonth = viewModel::showNextMonth
    )

    val habit = state.habit
    val date = openedDay?.let(LocalDate::parse)
    if (habit != null && date != null) {
        DaySheet(
            habit = habit,
            date = date,
            onDismiss = { openedDay = null },
            onSave = { amount, note ->
                openedDay = null
                viewModel.saveDay(date, amount, note)
            }
        )
    }
    state.celebration?.let { MilestoneDialog(it, onDismiss = viewModel::dismissCelebration) }
}

@Composable
fun HabitDetailsContent(
    state: HabitDetailsUiState,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onSelectHabit: (Long) -> Unit,
    onOpenDay: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val habit = state.habit
    if (habit == null) {
        LoadingContent()
        return
    }

    CenteredContent(Modifier.systemBarsPadding()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.padding(horizontal = 16.dp)) {
                CircleButton(R.drawable.ic_back, stringResource(R.string.back), onBack)
                Spacer(Modifier.weight(1f))
                CircleButton(
                    icon = R.drawable.ic_edit,
                    description = stringResource(R.string.edit_habit),
                    onClick = { onEdit(habit.id) }
                )
            }
            if (state.habits.size > 1) HabitSwitcher(state.habits, habit.id, onSelectHabit)
            Column(
                Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TodayCard(habit, state) { onOpenDay(state.today) }
                Figures(habit, state)
                MonthCard(habit, state, onOpenDay, onPreviousMonth, onNextMonth)
                YearCard(habit, state)
                SectionCard {
                    CardTitle(stringResource(R.string.achievements))
                    MilestoneRow(state.milestones, habit.color.fill())
                }
                if (state.notes.isNotEmpty()) NotesCard(state.notes, onOpenDay)
            }
        }
    }
}

@Composable
private fun CardTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics { heading() }
    )
}

/** Барлық әдеттің эмодзиі: тізімге қайтпай-ақ келесісіне өтуге болады. */
@Composable
private fun HabitSwitcher(habits: List<TrackedHabit>, selectedId: Long, onSelect: (Long) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        habits.forEach { habit ->
            val isSelected = habit.id == selectedId
            HabitIconTile(
                icon = habit.icon,
                containerColor = habit.color.fill(),
                size = 48.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(17.dp))
                    .selectable(isSelected, onClick = { onSelect(habit.id) })
                    .border(
                        width = 2.5.dp,
                        color = if (isSelected) habit.color.tint() else Color.Transparent,
                        shape = RoundedCornerShape(17.dp)
                    )
                    .semantics { contentDescription = habit.name }
            )
        }
    }
}

@Composable
private fun TodayCard(habit: TrackedHabit, state: HabitDetailsUiState, onOpen: () -> Unit) {
    val log = habit.logOn(state.today)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(habit.color.fill(), RoundedCornerShape(28.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                DayRing(
                    segments = listOf(RingSegment(habit.id, habit.color.tint(), log.progress)),
                    strokeWidth = 8.dp,
                    animated = true,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    modifier = Modifier.size(84.dp)
                )
                HabitIconTile(habit.icon, containerColor = Color.Transparent, size = 56.dp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    habit.name,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() }
                )
                if (habit.description.isNotEmpty()) {
                    Text(habit.description, style = MaterialTheme.typography.bodyMedium)
                }
                if (!habit.isSimple) {
                    Text(
                        LocalContext.current.amountText(log, habit.unit),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                habit.reminderTime?.let {
                    Text("⏰ $it", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
        PrimaryButton(stringResource(R.string.fill_today), onClick = onOpen)
    }
}

@Composable
private fun Figures(habit: TrackedHabit, state: HabitDetailsUiState) {
    val rowModifier = Modifier.height(IntrinsicSize.Min)
    val spacing = Arrangement.spacedBy(12.dp)
    val totalAmount = habit.log.values.sumOf { it.amount }
    Row(rowModifier, horizontalArrangement = spacing) {
        val modifier = Modifier.weight(1f).fillMaxHeight()
        FigureCard(
            stringResource(R.string.days_count, state.currentStreak),
            "🔥 " + stringResource(R.string.stats_current),
            modifier
        )
        FigureCard(
            stringResource(R.string.days_count, state.longestStreak),
            stringResource(R.string.stats_longest),
            modifier
        )
    }
    Row(rowModifier, horizontalArrangement = spacing) {
        val modifier = Modifier.weight(1f).fillMaxHeight()
        FigureCard(
            stringResource(R.string.days_count, habit.doneDates.size),
            stringResource(R.string.stats_total),
            modifier
        )
        if (habit.isSimple) {
            FigureCard(
                "${state.monthSummary?.percent ?: 0}%",
                monthTitle(state.month, state.today),
                modifier
            )
        } else {
            FigureCard(
                LocalContext.current.withUnit(totalAmount, habit.unit),
                stringResource(R.string.stats_amount),
                modifier
            )
        }
    }
}

@Composable
private fun MonthCard(
    habit: TrackedHabit,
    state: HabitDetailsUiState,
    onOpenDay: (LocalDate) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    SectionCard(contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp), spacing = 8.dp) {
        PeriodHeader(
            title = monthTitle(state.month, state.today),
            canGoBack = state.canGoBack,
            canGoForward = state.canGoForward,
            onBack = onPrevious,
            onForward = onNext
        )
        MonthGrid(state.month) { day -> HistoryDay(habit, day, state.today) { onOpenDay(day) } }
        state.monthSummary?.let {
            Text(
                stringResource(R.string.month_success, it.done, it.possible),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun YearCard(habit: TrackedHabit, state: HabitDetailsUiState) {
    val year = state.month.year
    val done = habit.doneDates.count { it.year == year }
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { CardTitle(stringResource(R.string.year_status, year)) }
            Text(
                stringResource(R.string.days_count, done),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        YearHeatmap(
            year = year,
            today = state.today,
            color = habit.color.tint(),
            description = stringResource(R.string.year_description, year, done)
        ) { day -> habit.log[day]?.progress ?: 0f }
    }
}

@Composable
private fun HistoryDay(
    habit: TrackedHabit,
    day: LocalDate,
    today: LocalDate,
    onClick: () -> Unit
) {
    val log = habit.logOn(day)
    val isCounted = habit.isActiveOn(day) && day <= today
    val date = dayAndMonth(day)
    val description = when {
        log.isDone -> stringResource(R.string.day_done, date)
        isCounted -> stringResource(R.string.day_missed, date)
        else -> date
    }
    val colors = MaterialTheme.colorScheme
    val fontSize = with(LocalDensity.current) { 14.dp.toSp() }
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(enabled = isCounted, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        if (log.isDone) {
            Box(Modifier.size(38.dp).background(habit.color.fill(), CircleShape))
        }
        if (isCounted) {
            DayRing(
                segments = listOf(RingSegment(habit.id, habit.color.tint(), log.progress)),
                strokeWidth = 3.dp,
                modifier = Modifier.size(38.dp)
            )
        }
        Text(
            "${day.dayOfMonth}",
            style = MaterialTheme.typography.titleSmall.copy(fontSize = fontSize),
            fontWeight = if (day == today) FontWeight.Bold else FontWeight.Medium,
            color = if (isCounted) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun NotesCard(notes: List<Pair<LocalDate, String>>, onOpenDay: (LocalDate) -> Unit) {
    SectionCard(spacing = 6.dp) {
        CardTitle(stringResource(R.string.notes))
        notes.forEach { (date, note) ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onOpenDay(date) }
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    dayAndMonth(date),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(note, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

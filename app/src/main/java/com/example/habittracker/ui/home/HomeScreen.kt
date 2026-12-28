package com.example.habittracker.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.domain.PartOfDay
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.domain.partOfDay
import com.example.habittracker.ui.components.CenteredContent
import com.example.habittracker.ui.components.CheckCircle
import com.example.habittracker.ui.components.CircleButton
import com.example.habittracker.ui.components.DayRing
import com.example.habittracker.ui.components.DaySheet
import com.example.habittracker.ui.components.EmptyHabits
import com.example.habittracker.ui.components.HabitCard
import com.example.habittracker.ui.components.LoadingContent
import com.example.habittracker.ui.components.MilestoneDialog
import com.example.habittracker.ui.components.QuoteCard
import com.example.habittracker.ui.components.RingSegment
import com.example.habittracker.ui.components.SegmentedSwitch
import com.example.habittracker.ui.components.StepButton
import com.example.habittracker.ui.components.amountText
import com.example.habittracker.ui.components.dayAndMonth
import com.example.habittracker.ui.components.weekdayName
import com.example.habittracker.ui.theme.PinkGradient
import com.example.habittracker.ui.theme.tint
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(
    onAddHabit: () -> Unit,
    onOpenHabit: (Long) -> Unit,
    onOpenQuote: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshQuote() }
    var openedHabitId by rememberSaveable { mutableStateOf<Long?>(null) }

    HomeContent(
        state = state,
        onSelectDate = viewModel::selectDate,
        onSelectFilter = viewModel::selectFilter,
        onMark = viewModel::markHabit,
        onOpenDay = { openedHabitId = it },
        onAddHabit = onAddHabit,
        onOpenQuote = onOpenQuote,
        onOpenSettings = onOpenSettings
    )

    state.allHabits.find { it.id == openedHabitId }?.let { habit ->
        DaySheet(
            habit = habit,
            date = state.selectedDate,
            onDismiss = { openedHabitId = null },
            onSave = { amount, note ->
                openedHabitId = null
                viewModel.saveDay(habit.id, amount, note)
            },
            onOpenDetails = {
                openedHabitId = null
                onOpenHabit(habit.id)
            }
        )
    }
    state.celebration?.let { MilestoneDialog(it, onDismiss = viewModel::dismissCelebration) }
}

@Composable
fun HomeContent(
    state: HomeUiState,
    onSelectDate: (LocalDate) -> Unit,
    onSelectFilter: (DayFilter) -> Unit,
    onMark: (Long) -> Unit,
    onOpenDay: (Long) -> Unit,
    onAddHabit: () -> Unit,
    onOpenQuote: () -> Unit,
    onOpenSettings: () -> Unit
) {
    if (state.isLoading) {
        LoadingContent()
        return
    }

    CenteredContent {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "header") { HomeHeader(state, onAddHabit, onOpenSettings) }

            if (state.allHabits.isEmpty()) {
                item(key = "empty") { EmptyHabits(onAddHabit) }
            } else {
                item(key = "week") { WeekStrip(state, onSelectDate) }
                item(key = "progress") { DayProgress(state) }
                item(key = "filter") {
                    SegmentedSwitch(
                        labels = DayFilter.entries.map { stringResource(it.label) },
                        selectedIndex = state.filter.ordinal,
                        onSelect = { onSelectFilter(DayFilter.entries[it]) }
                    )
                }
                if (state.shownHabits.isEmpty()) {
                    item(key = "nothing") { NothingToShow(state) }
                }
                items(state.shownHabits, key = { it.id }) { habit ->
                    TodayHabit(
                        habit = habit,
                        date = state.selectedDate,
                        streak = state.streaks[habit.id] ?: 0,
                        onMark = { onMark(habit.id) },
                        onOpen = { onOpenDay(habit.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            item(key = "quote") {
                QuoteCard(
                    quote = state.quote,
                    load = state.quoteLoad,
                    onOpen = onOpenQuote,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

private val DayFilter.label: Int
    get() = when (this) {
        DayFilter.ALL -> R.string.filter_all
        DayFilter.LEFT -> R.string.filter_left
        DayFilter.DONE -> R.string.filter_done
    }

@Composable
private fun HomeHeader(state: HomeUiState, onAddHabit: () -> Unit, onOpenSettings: () -> Unit) {
    val greeting = stringResource(
        when (partOfDay(LocalTime.now().hour)) {
            PartOfDay.MORNING -> R.string.greeting_morning
            PartOfDay.DAY -> R.string.greeting_day
            PartOfDay.EVENING -> R.string.greeting_evening
        }
    )
    val weekday = weekdayName(state.today).replaceFirstChar { it.uppercase() }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(
            Modifier
                .weight(1f)
                .padding(start = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$weekday, ${dayAndMonth(state.today)}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (state.userName.isEmpty()) greeting else "$greeting,\n${state.userName}",
                style = MaterialTheme.typography.headlineSmall,
                overflow = TextOverflow.Ellipsis
            )
        }
        CircleButton(
            icon = R.drawable.ic_settings,
            description = stringResource(R.string.settings_title),
            onClick = onOpenSettings
        )
        if (state.allHabits.isNotEmpty()) {
            CircleButton(
                icon = R.drawable.ic_add,
                description = stringResource(R.string.add_habit),
                onClick = onAddHabit,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

/** Соңғы жеті күн. Кеше белгілеуді ұмытса, сол күнді басып толтыруға болады. */
@Composable
private fun WeekStrip(state: HomeUiState, onSelect: (LocalDate) -> Unit) {
    val weekdays = stringArrayResource(R.array.weekdays_short)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .selectableGroup()
    ) {
        state.days.forEach { day ->
            val habits = state.allHabits.filter { it.isActiveOn(day) }
            val done = habits.count { it.isDoneOn(day) }
            val description =
                stringResource(R.string.chart_day, dayAndMonth(day), done, habits.size)
            StripDay(
                weekday = weekdays[day.dayOfWeek.value - 1],
                number = day.dayOfMonth,
                progress = if (habits.isEmpty()) 0f else done / habits.size.toFloat(),
                isSelected = day == state.selectedDate,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .selectable(day == state.selectedDate, onClick = { onSelect(day) })
                    .semantics { contentDescription = description }
            )
        }
    }
}

@Composable
private fun StripDay(
    weekday: String,
    number: Int,
    progress: Float,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    // Жеті күн тар экранға да сыюы керек, сондықтан қаріп өлшемі бекітілген.
    val fontSize = with(LocalDensity.current) { 13.dp.toSp() }
    val style = MaterialTheme.typography.labelMedium.copy(fontSize = fontSize)
    Column(
        modifier = modifier
            .background(if (isSelected) colors.surface else Color.Transparent)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val textColor = if (isSelected) colors.primary else colors.onSurfaceVariant
        Text(weekday, style = style, color = textColor, modifier = Modifier.clearAndSetSemantics { })
        Box(contentAlignment = Alignment.Center) {
            DayRing(
                segments = listOf(RingSegment(0, colors.primary, progress)),
                strokeWidth = 3.5.dp,
                animated = true,
                modifier = Modifier.size(36.dp)
            )
            Text(
                "$number",
                style = style,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
    }
}

/** Қызғылт карточка: күн шеңбері, орындалған сан және толық күндер сериясы. */
@Composable
private fun DayProgress(state: HomeUiState) {
    val done = state.doneCount
    val total = state.dayHabits.size
    val description = stringResource(R.string.home_progress, done, total)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PinkGradient, RoundedCornerShape(28.dp))
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
            contentAlignment = Alignment.Center
        ) {
            DayRing(
                segments = state.dayHabits.map {
                    RingSegment(it.id, Color.White, it.logOn(state.selectedDate).progress)
                },
                strokeWidth = 12.dp,
                animated = true,
                trackColor = Color.White.copy(alpha = 0.28f),
                modifier = Modifier
                    .size(116.dp)
                    .rotate(rememberFullDayRotation(isFull = total > 0 && done == total))
            )
            val fontSize = with(LocalDensity.current) { 28.dp.toSp() }
            Text(
                "$done/$total",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = fontSize),
                color = Color.White
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(
                    when {
                        total > 0 && done == total -> R.string.progress_full
                        done > 0 -> R.string.progress_going
                        else -> R.string.progress_start
                    }
                ),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                if (state.fullDayStreak > 0) {
                    "🔥 " + stringResource(R.string.full_streak, state.fullDayStreak)
                } else {
                    stringResource(R.string.full_streak_none)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}

/** Соңғы бөлік боялғанда шеңбер бір айналады және телефон жеңіл дірілдейді. */
@Composable
private fun rememberFullDayRotation(isFull: Boolean): Float {
    val rotation = remember { Animatable(0f) }
    val haptic = LocalHapticFeedback.current
    var wasFull by remember { mutableStateOf(isFull) }

    LaunchedEffect(isFull) {
        val hasJustFilled = isFull && !wasFull
        wasFull = isFull
        if (hasJustFilled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            rotation.snapTo(0f)
            rotation.animateTo(360f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
        }
    }
    return rotation.value
}

@Composable
private fun NothingToShow(state: HomeUiState) {
    Text(
        stringResource(
            when {
                state.dayHabits.isEmpty() -> R.string.calendar_no_habits
                state.filter == DayFilter.LEFT -> R.string.nothing_left
                else -> R.string.nothing_done
            }
        ),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp)
    )
}

@Composable
private fun TodayHabit(
    habit: TrackedHabit,
    date: LocalDate,
    streak: Int,
    onMark: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val log = habit.logOn(date)
    val details = listOfNotNull(
        if (habit.isSimple) null else LocalContext.current.amountText(log, habit.unit),
        if (streak > 0) "🔥 " + stringResource(R.string.days_count, streak) else null,
        if (log.note.isEmpty()) null else "📝 ${log.note}"
    )
    HabitCard(
        name = habit.name,
        subtitle = details.joinToString("  ").ifEmpty { stringResource(R.string.streak_none) },
        color = habit.color,
        icon = habit.icon,
        progress = log.progress,
        onClick = onOpen,
        modifier = modifier
    ) {
        val description = stringResource(R.string.mark_habit, habit.name)
        if (habit.isSimple) {
            CheckCircle(log.isDone, habit.color.tint(), description, onToggle = onMark)
        } else {
            // Мақсатқа жеткен соң кездейсоқ басу мөлшерді асырмайды, күн терезесі ашылады.
            StepButton(
                isDone = log.isDone,
                color = habit.color.tint(),
                description = description,
                onClick = if (log.isDone) onOpen else onMark
            )
        }
    }
}

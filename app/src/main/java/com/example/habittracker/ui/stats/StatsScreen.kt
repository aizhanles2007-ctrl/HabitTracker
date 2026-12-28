package com.example.habittracker.ui.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.domain.Milestone
import com.example.habittracker.domain.Report
import com.example.habittracker.domain.ReportPeriod
import com.example.habittracker.domain.ReportRow
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.ui.components.CenteredContent
import com.example.habittracker.ui.components.EmptyHabits
import com.example.habittracker.ui.components.FigureCard
import com.example.habittracker.ui.components.LoadingContent
import com.example.habittracker.ui.components.PeriodHeader
import com.example.habittracker.ui.components.ScreenTitle
import com.example.habittracker.ui.components.SectionCard
import com.example.habittracker.ui.components.SegmentedSwitch
import com.example.habittracker.ui.components.dateRange
import com.example.habittracker.ui.components.monthTitle
import com.example.habittracker.ui.theme.fill
import com.example.habittracker.ui.theme.tint
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun StatsScreen(
    onAddHabit: () -> Unit,
    onOpenAchievements: () -> Unit,
    viewModel: StatsViewModel = viewModel(factory = StatsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StatsContent(
        state = state,
        onSelectPeriod = viewModel::selectPeriod,
        onSelectHabit = viewModel::selectHabit,
        onPrevious = viewModel::showPrevious,
        onNext = viewModel::showNext,
        onAddHabit = onAddHabit,
        onOpenAchievements = onOpenAchievements
    )
}

@Composable
fun StatsContent(
    state: StatsUiState,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onSelectHabit: (Long?) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onAddHabit: () -> Unit,
    onOpenAchievements: () -> Unit
) {
    val report = state.report
    if (state.isLoading || report == null) {
        LoadingContent()
        return
    }

    CenteredContent {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val sides = Modifier.padding(horizontal = 16.dp)
            ScreenTitle(stringResource(R.string.stats_title), sides)
            if (state.habits.isEmpty()) {
                EmptyHabits(onAddHabit, sides)
                return@Column
            }
            SegmentedSwitch(
                labels = ReportPeriod.entries.map { stringResource(it.label) },
                selectedIndex = state.period.ordinal,
                onSelect = { onSelectPeriod(ReportPeriod.entries[it]) },
                modifier = sides
            )
            if (state.habits.size > 1) HabitFilter(state, onSelectHabit)
            SectionCard(sides, contentPadding = PaddingValues(12.dp), spacing = 10.dp) {
                PeriodHeader(
                    title = periodTitle(state.period, report, state.today),
                    canGoBack = state.canGoBack,
                    canGoForward = state.canGoForward,
                    onBack = onPrevious,
                    onForward = onNext
                )
                ReportGrid(state.period, report, state.today)
            }
            Totals(state, report, sides)
            AchievementsCard(state, onOpenAchievements, sides)
            SectionCard(sides) {
                Text(
                    stringResource(R.string.stats_by_habit),
                    style = MaterialTheme.typography.titleLarge
                )
                report.rows.sortedByDescending { it.summary.percent }.forEach { HabitBar(it) }
            }
        }
    }
}

private val ReportPeriod.label: Int
    get() = when (this) {
        ReportPeriod.WEEK -> R.string.period_week
        ReportPeriod.MONTH -> R.string.period_month
        ReportPeriod.YEAR -> R.string.period_year
    }

@Composable
private fun periodTitle(period: ReportPeriod, report: Report, today: LocalDate): String {
    val first = report.columns.first().days.first()
    return when (period) {
        ReportPeriod.WEEK -> dateRange(first, report.columns.last().days.last())
        ReportPeriod.MONTH -> monthTitle(YearMonth.from(first), today)
        ReportPeriod.YEAR -> stringResource(R.string.year_title, first.year)
    }
}

@Composable
private fun HabitFilter(state: StatsUiState, onSelect: (Long?) -> Unit) {
    Row(
        Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(stringResource(R.string.filter_all), state.selectedHabitId == null) {
            onSelect(null)
        }
        state.habits.forEach { habit: TrackedHabit ->
            FilterChip("${habit.icon.emoji} ${habit.name}", state.selectedHabitId == habit.id) {
                onSelect(habit.id)
            }
        }
    }
}

@Composable
private fun FilterChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = if (isSelected) colors.onPrimary else colors.onSurface,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isSelected) colors.primary else colors.surface)
            .selectable(isSelected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp)
    )
}

/** Жол = әдет, баған = күн немесе ай. Ең жақсы бағанның астында медаль тұрады. */
@Composable
private fun ReportGrid(period: ReportPeriod, report: Report, today: LocalDate) {
    // Айда 31 баған бар: атауы ұяшықтардың жанына сыймайды, сондықтан үстіне шығады.
    val isWide = period == ReportPeriod.MONTH
    val nameWidth = if (isWide) 0.dp else 100.dp
    Column(verticalArrangement = Arrangement.spacedBy(if (isWide) 10.dp else 6.dp)) {
        if (!isWide) GridRow(nameWidth) { ColumnLabels(period, report, today) }
        report.rows.forEach { row ->
            if (isWide) HabitName(row.habit)
            GridRow(nameWidth, row.habit.icon.emoji, row.habit.name) {
                Cells(row, isWide)
            }
        }
        if (isWide) GridRow(nameWidth) { ColumnLabels(period, report, today) }
        if (!isWide) {
            GridRow(
                nameWidth = nameWidth,
                emoji = "🏅",
                name = stringResource(
                    if (period == ReportPeriod.YEAR) R.string.best_month else R.string.best_day
                )
            ) {
                report.columns.forEach { column ->
                    GridCell { if (column.isBest) CellText("🏅") }
                }
            }
        }
    }
}

@Composable
private fun GridRow(
    nameWidth: Dp,
    emoji: String = "",
    name: String = "",
    cells: @Composable RowScope.() -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (nameWidth > 0.dp) {
            Row(Modifier.width(nameWidth), verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, style = MaterialTheme.typography.labelMedium)
                Text(
                    name,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
        cells()
    }
}

@Composable
private fun HabitName(habit: TrackedHabit) = Text(
    "${habit.icon.emoji} ${habit.name}",
    style = MaterialTheme.typography.labelMedium
)

@Composable
private fun RowScope.GridCell(content: @Composable () -> Unit) {
    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun RowScope.Cells(row: ReportRow, isWide: Boolean) {
    val tint = row.habit.color.tint()
    val fill = row.habit.color.fill()
    val track = MaterialTheme.colorScheme.surfaceVariant
    val description = stringResource(R.string.days_of, row.summary.done, row.summary.possible)
    Row(
        Modifier
            .weight(1f)
            .clearAndSetSemantics { contentDescription = "${row.habit.name}: $description" }
    ) {
        row.cells.forEach { value ->
            GridCell {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isWide) 1.dp else 2.5.dp)
                        .height(if (isWide) 22.dp else 26.dp)
                        .background(
                            when {
                                value == null -> track.copy(alpha = 0.4f)
                                value == 0f -> track
                                else -> lerp(fill, tint, value * value)
                            },
                            RoundedCornerShape(if (isWide) 3.dp else 8.dp)
                        )
                )
            }
        }
    }
}

@Composable
private fun RowScope.ColumnLabels(
    period: ReportPeriod,
    report: Report,
    today: LocalDate
) {
    val weekdays = stringArrayResource(R.array.weekdays_short)
    report.columns.forEachIndexed { index, column ->
        val day = column.days.first()
        GridCell {
            CellText(
                text = when (period) {
                    ReportPeriod.WEEK -> weekdays[index]
                    ReportPeriod.MONTH -> if (index % 7 == 0) "${day.dayOfMonth}" else ""
                    ReportPeriod.YEAR -> "${day.monthValue}"
                },
                isBold = today in column.days
            )
        }
    }
}

@Composable
private fun CellText(text: String, isBold: Boolean = false) {
    val fontSize = with(LocalDensity.current) { 12.dp.toSp() }
    Text(
        text,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = fontSize),
        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
        color = if (isBold) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        // Айлық бағандар жіңішке, сан көрші бағанның астына шыға алады.
        modifier = Modifier.wrapContentWidth(unbounded = true)
    )
}

@Composable
private fun Totals(state: StatsUiState, report: Report, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val rowModifier = Modifier.height(IntrinsicSize.Min)
        val spacing = Arrangement.spacedBy(12.dp)
        Row(rowModifier, horizontalArrangement = spacing) {
            val card = Modifier.weight(1f).fillMaxHeight()
            FigureCard(
                "${report.summary.percent}%", stringResource(R.string.total_percent), card
            )
            FigureCard(
                stringResource(R.string.days_count, report.fullDays),
                stringResource(R.string.total_full_days),
                card
            )
        }
        Row(rowModifier, horizontalArrangement = spacing) {
            val card = Modifier.weight(1f).fillMaxHeight()
            FigureCard("${report.summary.done}", stringResource(R.string.total_marks), card)
            FigureCard(
                stringResource(R.string.days_count, state.longestStreak),
                stringResource(R.string.full_longest),
                card
            )
        }
    }
}

@Composable
private fun AchievementsCard(state: StatsUiState, onOpen: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onOpen,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "👑 " + stringResource(R.string.achievements),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    stringResource(
                        R.string.badges_count,
                        state.earnedBadges,
                        state.habits.size * Milestone.entries.size
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(painterResource(R.drawable.ic_next), contentDescription = null)
        }
    }
}

@Composable
private fun HabitBar(row: ReportRow) {
    val summary = row.summary
    val fraction by animateFloatAsState(
        targetValue = if (summary.possible == 0) 0f else summary.done / summary.possible.toFloat(),
        animationSpec = tween(durationMillis = 500),
        label = "bar"
    )
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) { },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "${row.habit.icon.emoji} ${row.habit.name}",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(R.string.days_of, summary.done, summary.possible),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            val color: Color = row.habit.color.tint()
            Box(Modifier.fillMaxWidth(fraction).height(10.dp).background(color, CircleShape))
        }
    }
}

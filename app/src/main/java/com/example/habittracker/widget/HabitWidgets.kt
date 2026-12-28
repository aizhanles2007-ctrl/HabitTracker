package com.example.habittracker.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.habittracker.HabitApp
import com.example.habittracker.R
import com.example.habittracker.domain.HabitStatistics
import com.example.habittracker.domain.StreakCalculator
import com.example.habittracker.ui.components.amountText
import com.example.habittracker.ui.theme.pastel
import com.example.habittracker.ui.theme.strong
import com.example.habittracker.work.NotificationHelper
import com.example.habittracker.work.markOutsideApp
import java.time.YearMonth

/** Барлық виджетке ортақ негіз: деректі оқып, қызғылт карточканың ішіне салады. */
abstract class HabitWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadWidgetData(context)
        provideContent { WidgetCard(data) }
    }

    @Composable
    private fun WidgetCard(data: WidgetData) {
        val context = LocalContext.current
        val openApp =
            actionStartActivity(NotificationHelper.openAppIntent(context, NotificationHelper.HOME_LINK))
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(WidgetColors(data.isDark).background)
                .cornerRadius(24.dp)
                .padding(12.dp)
                .clickable(openApp),
            contentAlignment = Alignment.Center
        ) {
            if (data.habits.isEmpty()) {
                Label(context.getString(R.string.home_empty_title), WidgetColors(data.isDark).text)
            } else {
                Content(data, WidgetColors(data.isDark))
            }
        }
    }

    @Composable
    protected abstract fun Content(data: WidgetData, colors: WidgetColors)
}

@Composable
private fun Label(
    text: String,
    color: Color,
    modifier: GlanceModifier = GlanceModifier,
    size: TextUnit = 14.sp,
    isBold: Boolean = false,
    align: TextAlign = TextAlign.Start
) = Text(
    text = text,
    maxLines = 1,
    modifier = modifier,
    style = TextStyle(
        color = ColorProvider(color),
        fontSize = size,
        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
        textAlign = align
    )
)

/** Бүгінгі әдеттер. «+» қолданбаны ашпай-ақ бір қадам қосады. */
class TodayWidget : HabitWidget() {

    @Composable
    override fun Content(data: WidgetData, colors: WidgetColors) {
        val context = LocalContext.current
        val width = LocalSize.current.width - 24.dp
        Column(GlanceModifier.fillMaxSize()) {
            Label(
                "${context.getString(R.string.tab_today)}  ${data.done}/${data.habits.size}",
                colors.accent,
                GlanceModifier.padding(start = 4.dp, bottom = 8.dp),
                size = 16.sp,
                isBold = true
            )
            LazyColumn(GlanceModifier.fillMaxSize()) {
                itemsIndexed(data.habits, itemId = { _, habit -> habit.id }) { index, _ ->
                    HabitRow(data, index, width, colors)
                }
            }
        }
    }

    @Composable
    private fun HabitRow(data: WidgetData, index: Int, width: Dp, colors: WidgetColors) {
        val context = LocalContext.current
        val habit = data.habits[index]
        val log = habit.logOn(data.today)
        val fill = habit.color.pastel(data.isDark)
        val streak = StreakCalculator.current(habit.doneDates, data.today)
        val details = listOfNotNull(
            if (habit.isSimple) null else context.amountText(log, habit.unit),
            if (streak > 0) "🔥 $streak" else null
        ).joinToString("  ")

        Column {
            Box(
                GlanceModifier
                    .fillMaxWidth()
                    .height(ROW_HEIGHT)
                    .background(fill.copy(alpha = 0.35f))
                    .cornerRadius(16.dp)
            ) {
                // Толған бөлігі: ені прогреске тең.
                Box(
                    GlanceModifier
                        .width(width * log.progress)
                        .height(ROW_HEIGHT)
                        .background(fill)
                ) { }
                Row(
                    modifier = GlanceModifier.fillMaxSize().padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Label(habit.icon.emoji, colors.text, size = 20.sp)
                    Column(GlanceModifier.defaultWeight().padding(horizontal = 10.dp)) {
                        Label(habit.name, colors.text, isBold = true)
                        if (details.isNotEmpty()) Label(details, colors.muted, size = 12.sp)
                    }
                    Label(
                        text = if (log.isDone) "✓" else "+",
                        color = habit.color.strong(data.isDark),
                        size = 22.sp,
                        isBold = true,
                        align = TextAlign.Center,
                        modifier = GlanceModifier
                            .size(40.dp)
                            .padding(top = 6.dp)
                            .background(colors.background)
                            .cornerRadius(20.dp)
                            .clickable(
                                actionRunCallback<MarkAction>(
                                    actionParametersOf(MarkAction.HABIT_ID to habit.id)
                                )
                            )
                    )
                }
            }
            Spacer(GlanceModifier.height(6.dp))
        }
    }

    private companion object {
        val ROW_HEIGHT = 52.dp
    }
}

class MarkAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val container = (context.applicationContext as HabitApp).container
        markOutsideApp(container, parameters[HABIT_ID] ?: return)
        updateAllWidgets(context)
    }

    companion object {
        val HABIT_ID = ActionParameters.Key<Long>("habit_id")
    }
}

/** Күн шеңбері мен орындалған сан. */
class RingWidget : HabitWidget() {

    @Composable
    override fun Content(data: WidgetData, colors: WidgetColors) {
        val size: DpSize = LocalSize.current
        val side = minOf(size.width, size.height) - 24.dp
        val density = LocalContext.current.resources.displayMetrics.density
        Box(contentAlignment = Alignment.Center) {
            Image(
                provider = ImageProvider(drawDayRing(data, (side.value * density).toInt())),
                contentDescription = null,
                modifier = GlanceModifier.size(side)
            )
            Label(
                "${data.done}/${data.habits.size}",
                colors.text,
                size = (side.value * 0.2f).sp,
                isBold = true
            )
        }
    }
}

/** Апта кестесі: жол = әдет, нүкте = күн. */
class WeekWidget : HabitWidget() {

    @Composable
    override fun Content(data: WidgetData, colors: WidgetColors) {
        val week = HabitStatistics.weekOf(data.today)
        val weekdays = LocalContext.current.resources.getStringArray(R.array.weekdays_short)
        val rows = ((LocalSize.current.height.value - 24 - 20) / 26).toInt().coerceAtLeast(1)
        Column(GlanceModifier.fillMaxSize()) {
            Row(GlanceModifier.fillMaxWidth().height(20.dp)) {
                Label("", colors.text, GlanceModifier.defaultWeight())
                weekdays.forEachIndexed { index, name ->
                    val isToday = week[index] == data.today
                    Label(
                        name,
                        if (isToday) colors.accent else colors.muted,
                        GlanceModifier.size(DOT_CELL, 20.dp),
                        size = 11.sp,
                        isBold = isToday,
                        align = TextAlign.Center
                    )
                }
            }
            data.habits.take(minOf(rows, MAX_ROWS)).forEach { habit ->
                Row(
                    GlanceModifier.fillMaxWidth().height(26.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Label(
                        "${habit.icon.emoji} ${habit.name}",
                        colors.text,
                        GlanceModifier.defaultWeight(),
                        size = 13.sp
                    )
                    week.forEach { day ->
                        val color = if (habit.isDoneOn(day)) habit.color.strong(data.isDark) else colors.track
                        Box(
                            GlanceModifier.size(DOT_CELL, 26.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(GlanceModifier.size(16.dp).background(color).cornerRadius(8.dp)) { }
                        }
                    }
                }
            }
        }
    }

    private companion object {
        val DOT_CELL = 24.dp
        const val MAX_ROWS = 8
    }
}

/** Осы айдың күнтізбесі. */
class MonthWidget : HabitWidget() {

    @Composable
    override fun Content(data: WidgetData, colors: WidgetColors) {
        val context = LocalContext.current
        val density = context.resources.displayMetrics.density
        val width = LocalSize.current.width - 24.dp
        val height = LocalSize.current.height - 24.dp - TITLE_HEIGHT
        val month = context.resources.getStringArray(R.array.months)[
            YearMonth.from(data.today).monthValue - 1
        ].replaceFirstChar { it.uppercase() }
        Column(GlanceModifier.fillMaxSize()) {
            Label(
                month,
                colors.accent,
                GlanceModifier.fillMaxWidth().height(TITLE_HEIGHT),
                size = 16.sp,
                isBold = true
            )
            Image(
                provider = ImageProvider(
                    drawMonth(
                        data,
                        (width.value * density).toInt(),
                        (height.value * density).toInt()
                    )
                ),
                contentDescription = null,
                modifier = GlanceModifier.fillMaxSize()
            )
        }
    }

    private companion object {
        val TITLE_HEIGHT = 28.dp
    }
}

class TodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = TodayWidget()
}

class RingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = RingWidget()
}

class WeekWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = WeekWidget()
}

class MonthWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = MonthWidget()
}

suspend fun updateAllWidgets(context: Context) {
    listOf(TodayWidget(), RingWidget(), WeekWidget(), MonthWidget()).forEach { it.updateAll(context) }
}

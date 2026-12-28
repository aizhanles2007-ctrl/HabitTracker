package com.example.habittracker.ui.theme

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.example.habittracker.R
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.domain.HabitIcon

/** Қанық реңк: шеңбер, диаграмма және батырмалар. */
fun HabitColor.strong(isDark: Boolean): Color = if (isDark) {
    when (this) {
        HabitColor.ROSE -> Color(0xFFFF7FA8)
        HabitColor.CORAL -> Color(0xFFFF9478)
        HabitColor.GOLD -> Color(0xFFF7C65B)
        HabitColor.GREEN -> Color(0xFF8AD68F)
        HabitColor.TEAL -> Color(0xFF5ED0CF)
        HabitColor.BLUE -> Color(0xFF7DB8FF)
        HabitColor.INDIGO -> Color(0xFF9DA6FF)
        HabitColor.PLUM -> Color(0xFFC79BFF)
    }
} else {
    when (this) {
        HabitColor.ROSE -> Color(0xFFEC4C80)
        HabitColor.CORAL -> Color(0xFFF07150)
        HabitColor.GOLD -> Color(0xFFDD9A12)
        HabitColor.GREEN -> Color(0xFF4FA75A)
        HabitColor.TEAL -> Color(0xFF17A3A5)
        HabitColor.BLUE -> Color(0xFF3F8AE8)
        HabitColor.INDIGO -> Color(0xFF6470DB)
        HabitColor.PLUM -> Color(0xFFA066DF)
    }
}

/** Карточканың толған бөлігі: үстінде негізгі мәтін анық оқылады. */
fun HabitColor.pastel(isDark: Boolean): Color = if (isDark) {
    when (this) {
        HabitColor.ROSE -> Color(0xFF7A2E4B)
        HabitColor.CORAL -> Color(0xFF7A3A2C)
        HabitColor.GOLD -> Color(0xFF6A4E17)
        HabitColor.GREEN -> Color(0xFF2F5C38)
        HabitColor.TEAL -> Color(0xFF1C5A5C)
        HabitColor.BLUE -> Color(0xFF274F80)
        HabitColor.INDIGO -> Color(0xFF3C437F)
        HabitColor.PLUM -> Color(0xFF573A7C)
    }
} else {
    when (this) {
        HabitColor.ROSE -> Color(0xFFFFC4D6)
        HabitColor.CORAL -> Color(0xFFFFD0C0)
        HabitColor.GOLD -> Color(0xFFFFE5A3)
        HabitColor.GREEN -> Color(0xFFC6EBBE)
        HabitColor.TEAL -> Color(0xFFB9EAE8)
        HabitColor.BLUE -> Color(0xFFC3E1FF)
        HabitColor.INDIGO -> Color(0xFFCFD4FB)
        HabitColor.PLUM -> Color(0xFFE5D2FF)
    }
}

@Composable
@ReadOnlyComposable
fun HabitColor.tint(): Color = strong(LocalDarkTheme.current)

@Composable
@ReadOnlyComposable
fun HabitColor.fill(): Color = pastel(LocalDarkTheme.current)

/** Қанық реңктің үстіндегі белгі. */
val onTint: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalDarkTheme.current) Night else Color.White

@get:StringRes
val HabitColor.label: Int
    get() = when (this) {
        HabitColor.ROSE -> R.string.color_rose
        HabitColor.CORAL -> R.string.color_coral
        HabitColor.GOLD -> R.string.color_gold
        HabitColor.GREEN -> R.string.color_green
        HabitColor.TEAL -> R.string.color_teal
        HabitColor.BLUE -> R.string.color_blue
        HabitColor.INDIGO -> R.string.color_indigo
        HabitColor.PLUM -> R.string.color_plum
    }

@get:StringRes
val HabitIcon.label: Int
    get() = when (this) {
        HabitIcon.WATER -> R.string.icon_water
        HabitIcon.BOOK -> R.string.icon_book
        HabitIcon.RUN -> R.string.icon_run
        HabitIcon.SLEEP -> R.string.icon_sleep
        HabitIcon.YOGA -> R.string.icon_yoga
        HabitIcon.WALK -> R.string.icon_walk
        HabitIcon.FOOD -> R.string.icon_food
        HabitIcon.HEALTH -> R.string.icon_health
        HabitIcon.WRITE -> R.string.icon_write
        HabitIcon.STUDY -> R.string.icon_study
        HabitIcon.MUSIC -> R.string.icon_music
        HabitIcon.ART -> R.string.icon_art
        HabitIcon.NATURE -> R.string.icon_nature
        HabitIcon.CLEAN -> R.string.icon_clean
        HabitIcon.MONEY -> R.string.icon_money
        HabitIcon.HEART -> R.string.icon_heart
    }

package com.example.habittracker.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.habittracker.R

enum class MainTab(val route: String, @param:DrawableRes val icon: Int, @param:StringRes val label: Int) {
    TODAY("home", R.drawable.ic_tab_today, R.string.tab_today),
    HABITS("habits", R.drawable.ic_tab_habits, R.string.tab_habits),
    FOCUS("focus", R.drawable.ic_tab_focus, R.string.tab_focus),
    CALENDAR("calendar", R.drawable.ic_tab_calendar, R.string.tab_calendar),
    STATS("stats", R.drawable.ic_tab_stats, R.string.tab_stats)
}

/** Экран шетіне тимей тұратын дөңгелек жолақ. */
@Composable
fun BottomBar(currentRoute: String?, onSelect: (MainTab) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            modifier = Modifier.widthIn(max = 560.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(6.dp)
                    .selectableGroup()
            ) {
                MainTab.entries.forEach { tab ->
                    TabItem(
                        tab = tab,
                        isSelected = tab.route == currentRoute,
                        onClick = { onSelect(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TabItem(
    tab: MainTab,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (isSelected) {
                    MaterialTheme.colorScheme.surfaceVariant
                } else {
                    Color.Transparent
                }
            )
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Icon(
            painterResource(tab.icon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        // Бес атау тар экранға сыюы үшін жүйелік қаріп өлшемін шектейміз.
        val density = LocalDensity.current
        val labelDensity = Density(density.density, density.fontScale.coerceAtMost(1f))
        CompositionLocalProvider(LocalDensity provides labelDensity) {
            Text(
                stringResource(tab.label),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = color,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

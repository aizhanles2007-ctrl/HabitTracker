package com.example.habittracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.domain.Milestone

/** 7, 30 және 100 күндік үш белгі. Ашылмағаны бозғылт тұрады. */
@Composable
fun MilestoneRow(earned: List<Milestone>, color: Color) {
    Row(Modifier.fillMaxWidth()) {
        Milestone.entries.forEach { milestone ->
            MilestoneBadge(milestone, milestone in earned, color, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MilestoneBadge(
    milestone: Milestone,
    isEarned: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val days = stringResource(R.string.days_count, milestone.days)
    val description = stringResource(
        if (isEarned) R.string.badge_earned else R.string.badge_locked,
        milestone.days
    )
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(
                    if (isEarned) color else MaterialTheme.colorScheme.surfaceVariant,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            val size = with(LocalDensity.current) { 30.dp.toSp() }
            Text(
                milestone.emoji,
                fontSize = size,
                lineHeight = size * 1.2f,
                modifier = Modifier.alpha(if (isEarned) 1f else 0.3f)
            )
        }
        Text(
            days,
            style = MaterialTheme.typography.labelMedium,
            color = if (isEarned) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}
